package net.ejibarra.pathtoimmortals.item.empowerment;

import net.ejibarra.pathtoimmortals.item.ModItems;
import net.ejibarra.pathtoimmortals.network.ModMessages;
import net.ejibarra.pathtoimmortals.origin.OriginEssenceCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class WeaponEmpowermentManager {
    private static final String ACTIVE_TAG = "WeaponEmpowered";
    private static final String NEXT_DRAIN_TAG = "WeaponEmpowermentNextDrain";

    private static final String OWNER_TAG = "EmpowermentOwner";
    private static final String SESSION_TAG = "EmpowermentSession";
    private static final String EXPIRES_TAG = "EmpowermentExpires";
    private record Session(ItemStack stack, UUID token) {}
    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private WeaponEmpowermentManager() {}

    public static boolean isEmpowerable(ItemStack stack) {
        return stack.getItem() instanceof EmpowerableWeapon weapon && weapon.supportsEmpowerment();
    }

    public static boolean isEmpowered(ItemStack stack) {
        return isEmpowerable(stack) && stack.hasTag() && stack.getTag().getBoolean(ACTIVE_TAG);
    }

    public static double getDrainRate(ItemStack stack) {
        return stack.getItem() instanceof EmpowerableWeapon weapon
                ? weapon.getEmpowermentStats().drainRate() : 0.0;
    }

    public static int getEssenceCost(ItemStack stack, int maxEssence) {
        return Math.max(1, (int) Math.ceil(maxEssence * getDrainRate(stack)));
    }

    private static boolean matches(ServerPlayer player, ItemStack stack, Session session) {
        return session != null && isEmpowered(stack)
                && stack.getTag().hasUUID(OWNER_TAG)
                && stack.getTag().getUUID(OWNER_TAG).equals(player.getUUID())
                && stack.getTag().hasUUID(SESSION_TAG)
                && stack.getTag().getUUID(SESSION_TAG).equals(session.token());
    }

    public static void clearTags(ItemStack stack) {
        stack.removeTagKey(ACTIVE_TAG);
        stack.removeTagKey(OWNER_TAG);
        stack.removeTagKey(SESSION_TAG);
        stack.removeTagKey(EXPIRES_TAG);
    }

    public static ItemStack findEmpoweredWeapon(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        ItemStack active = ItemStack.EMPTY;
        boolean changed = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!isEmpowered(stack)) continue;
            if (active.isEmpty() && matches(player, stack, session)) active = stack;
            else { clearTags(stack); changed = true; }
        }
        // The cursor is treated as outside the personal inventory.
        ItemStack carried = player.containerMenu.getCarried();
        if (isEmpowered(carried)) { clearTags(carried); changed = true; }
        for (Slot slot : player.containerMenu.slots) {
            if (slot.container == player.getInventory()) continue;
            ItemStack stack = slot.getItem();
            if (isEmpowered(stack)) {
                clearTags(stack);
                slot.setChanged();
                changed = true;
            }
        }
        if (active.isEmpty() && session != null) {
            clearTags(session.stack());
            SESSIONS.remove(player.getUUID());
            player.getPersistentData().remove(NEXT_DRAIN_TAG);
            changed = true;
        } else if (!active.isEmpty() && active != session.stack()) {
            SESSIONS.put(player.getUUID(), new Session(active, session.token()));
        }
        if (changed) syncInventory(player);
        return active;
    }

    public static void onDropped(ServerPlayer player, ItemStack stack) {
        if (!isEmpowered(stack)) return;
        Session session = SESSIONS.get(player.getUUID());
        if (matches(player, stack, session)) {
            clearTags(session.stack());
            SESSIONS.remove(player.getUUID());
            player.getPersistentData().remove(NEXT_DRAIN_TAG);
        }
        clearTags(stack);
        syncInventory(player);
    }

    public static void endSession(ServerPlayer player) {
        Session session = SESSIONS.remove(player.getUUID());
        if (session != null) clearTags(session.stack());
        findEmpoweredWeapon(player);
        player.getPersistentData().remove(NEXT_DRAIN_TAG);
        syncInventory(player);
    }

    public static void clearSessions() {
        for (Session session : SESSIONS.values()) clearTags(session.stack());
        SESSIONS.clear();
    }

    public static void toggle(ServerPlayer player) {
        if (!player.isAlive() || player.isRemoved() || player.isSpectator()) return;
        ItemStack active = findEmpoweredWeapon(player);
        if (!active.isEmpty()) {
            deactivate(player, active, "Weapon empowerment: OFF");
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!isEmpowerable(held)) return;
        player.getCapability(OriginEssenceCapability.ORIGIN_ESSENCE).ifPresent(essence -> {
            int cost = getEssenceCost(held, essence.getMax());
            if (!essence.consumeEssence(cost)) {
                player.displayClientMessage(Component.literal("Not enough Origin Essence!"), true);
                return;
            }
            UUID token = UUID.randomUUID();
            held.getOrCreateTag().putBoolean(ACTIVE_TAG, true);
            held.getOrCreateTag().putUUID(OWNER_TAG, player.getUUID());
            held.getOrCreateTag().putUUID(SESSION_TAG, token);
            SESSIONS.put(player.getUUID(), new Session(held, token));
            player.getPersistentData().putLong(NEXT_DRAIN_TAG, player.server.overworld().getGameTime() + 20);
            ModMessages.syncOriginEssence(player, essence);
            syncInventory(player);
            player.displayClientMessage(Component.literal("Weapon empowerment: ON"), true);
        });
    }

    public static void serverTick(ServerPlayer player) {
        if (!player.isAlive() || player.isRemoved() || player.isSpectator()) {
            if (SESSIONS.containsKey(player.getUUID())) endSession(player);
            else if (player.isAlive() && !player.isRemoved()) findEmpoweredWeapon(player);
            return;
        }
        ItemStack active = findEmpoweredWeapon(player);
        if (active.isEmpty()) return;
        long now = player.server.overworld().getGameTime();
        if (now < player.getPersistentData().getLong(NEXT_DRAIN_TAG)) return;
        var essence = player.getCapability(OriginEssenceCapability.ORIGIN_ESSENCE).orElse(null);
        if (essence == null) {
            deactivate(player, active, "Weapon empowerment ended: essence unavailable");
            return;
        }
        int cost = getEssenceCost(active, essence.getMax());
        if (!essence.consumeEssence(cost)) {
            deactivate(player, active, "Weapon empowerment ended: insufficient essence");
            return;
        }
        ModMessages.syncOriginEssence(player, essence);
        player.getPersistentData().putLong(NEXT_DRAIN_TAG, now + 20);
    }

    public static void deactivate(ServerPlayer player, ItemStack stack, String message) {
        clearTags(stack);
        SESSIONS.remove(player.getUUID());
        player.getPersistentData().remove(NEXT_DRAIN_TAG);
        syncInventory(player);
        player.displayClientMessage(Component.literal(message), true);
    }

    private static void syncInventory(ServerPlayer player) {
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
    }
}