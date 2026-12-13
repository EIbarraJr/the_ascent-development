package net.ejibarra.pathtoimmortals.item.custom;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.ejibarra.pathtoimmortals.attributes.ModAttributes;
import net.ejibarra.pathtoimmortals.item.empowerment.EmpowerableWeapon;
import net.ejibarra.pathtoimmortals.item.empowerment.EmpowermentStats;
import net.ejibarra.pathtoimmortals.item.empowerment.WeaponEmpowermentManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public class StatSwordItems extends SwordItem implements EmpowerableWeapon {
    private final EmpowermentStats empowermentStats;
    // extra bonuses (on top of vanilla base from SwordItem)
    private final double extraDamage;       // flat +damage (ADDITION)
    private final double damagePercent;     // +% total damage (0.05 = +5%, MULTIPLY_TOTAL)
    private final double extraAtkSpeed;     // flat change to attack speed (ADDITION)  e.g. +0.4 faster, or -0.4 slower
    private final double atkSpeedPercent;   // +% to attack speed (rare; keep small)
    private final double moveSpeedWhileHeld;// +% move speed in hand (0.03 = +3%)
    private final double critChance; // 0.10 = 10%
    private final double critDamage; // 0.50 = +50% damage on crit (so 1.5x total)

    public StatSwordItems(Tier tier,
                          int baseDamageBonus, float baseAttackSpeed,
                          Item.Properties props,
                          double extraDamage, double damagePercent,
                          double extraAtkSpeed, double atkSpeedPercent,
                          double moveSpeedWhileHeld,
                          double critChance, double critDamage) {
        this(tier, baseDamageBonus, baseAttackSpeed, props, extraDamage, damagePercent,
                extraAtkSpeed, atkSpeedPercent, moveSpeedWhileHeld, critChance, critDamage, EmpowermentStats.NONE);
    }

    public StatSwordItems(Tier tier, int baseDamageBonus, float baseAttackSpeed,
                          Item.Properties props, double extraDamage, double damagePercent,
                          double extraAtkSpeed, double atkSpeedPercent, double moveSpeedWhileHeld,
                          double critChance, double critDamage, EmpowermentStats empowermentStats) {
        super(tier, baseDamageBonus, baseAttackSpeed, props);
        this.empowermentStats = empowermentStats;
        this.extraDamage = extraDamage;
        this.damagePercent = damagePercent;
        this.extraAtkSpeed = extraAtkSpeed;
        this.atkSpeedPercent = atkSpeedPercent;
        this.moveSpeedWhileHeld = moveSpeedWhileHeld;
        this.critChance = critChance;
        this.critDamage = critDamage;
    }

    private static UUID seededUUID(String key) {
        return UUID.nameUUIDFromBytes(("pathtoimmortals:" + key).getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return buildModifiers(slot, EmpowermentStats.NONE);
    }

    @Override
    public EmpowermentStats getEmpowermentStats() {
        return empowermentStats;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        return buildModifiers(slot, WeaponEmpowermentManager.isEmpowered(stack)
                ? empowermentStats : EmpowermentStats.NONE);
    }

    private Multimap<Attribute, AttributeModifier> buildModifiers(EquipmentSlot slot, EmpowermentStats bonus) {
        double damagePercent = this.damagePercent + bonus.damagePercent();
        double critChance = this.critChance + bonus.critChance();
        double critDamage = this.critDamage + bonus.critDamage();
        // Start from vanilla SwordItem’s base modifiers (damage & attack speed)
        Multimap<Attribute, AttributeModifier> base = super.getDefaultAttributeModifiers(slot);
        if (slot != EquipmentSlot.MAINHAND) return base;

        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        b.putAll(base);

        // Extra flat damage
        if (extraDamage != 0.0) {
            b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                    seededUUID(getDescriptionId() + ":atk_add"),
                    "Sword extra damage",
                    extraDamage,
                    AttributeModifier.Operation.ADDITION));
        }

        // Percent damage (scales final)
        if (damagePercent != 0.0) {
            b.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                    seededUUID(getDescriptionId() + ":atk_pct"),
                    "Sword damage %",
                    damagePercent,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        // Flat attack speed (vanilla uses ADDITION)
        if (extraAtkSpeed != 0.0) {
            b.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                    seededUUID(getDescriptionId() + ":speed_add"),
                    "Sword attack speed",
                    extraAtkSpeed,
                    AttributeModifier.Operation.ADDITION));
        }

        // Percent attack speed (careful—easy to break balance)
        if (atkSpeedPercent != 0.0) {
            b.put(Attributes.ATTACK_SPEED, new AttributeModifier(
                    seededUUID(getDescriptionId() + ":speed_pct"),
                    "Sword attack speed %",
                    atkSpeedPercent,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        // Optional: movement speed while held
        if (moveSpeedWhileHeld != 0.0) {
            b.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(
                    seededUUID(getDescriptionId() + ":movespd_held"),
                    "Move speed while holding sword",
                    moveSpeedWhileHeld,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }

        // Crit chance
        if (critChance != 0.0) {
            b.put(ModAttributes.CRIT_CHANCE.get(), new AttributeModifier(
                    seededUUID(getDescriptionId() + ":crit_chance"),
                    "Crit chance",
                    critChance,
                    AttributeModifier.Operation.ADDITION));
        }


// Crit damage (extra multiplier on crit)
        if (critDamage != 0.0) {
            b.put(ModAttributes.CRIT_DAMAGE.get(), new AttributeModifier(
                    seededUUID(getDescriptionId() + ":crit_damage"),
                    "Crit damage",
                    critDamage,
                    AttributeModifier.Operation.ADDITION));
        }

        return b.build();
    }

    @Override
    public void appendHoverText(ItemStack stack,
                                @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level,
                                java.util.List<Component> tooltip,
                                net.minecraft.world.item.TooltipFlag flag) {

        boolean empowerable = supportsEmpowerment();
        boolean active = WeaponEmpowermentManager.isEmpowered(stack);

        EmpowermentStats bonus = active
                ? empowermentStats : EmpowermentStats.NONE;

        double currentDamagePercent = damagePercent + bonus.damagePercent();
        double currentCritChance = critChance + bonus.critChance();
        double currentCritDamage = critDamage + bonus.critDamage();

        tooltip.add(Component.translatable("tooltip.pathtoimmortals.weapon_stats")
                .withStyle(ChatFormatting.GOLD));

        if (empowerable) {
            tooltip.add(Component.translatable(active
                            ? "tooltip.pathtoimmortals.empowerment.active"
                            : "tooltip.pathtoimmortals.empowerment.idle")
                    .withStyle(active ? ChatFormatting.GREEN : ChatFormatting.GRAY));

            tooltip.add(Component.translatable(active
                                    ? "tooltip.pathtoimmortals.empowerment.deactivate"
                                    : "tooltip.pathtoimmortals.empowerment.activate",
                            Component.keybind("key.pathtoimmortals.weapon_empowerment"))
                    .withStyle(ChatFormatting.AQUA));
        }

        boolean showDetails = true;
        try {
            showDetails = net.minecraft.client.gui.screens.Screen.hasAltDown();
        } catch (Throwable ignored) {}

        if (!showDetails) {
            tooltip.add(Component.translatable("tooltip.pathtoimmortals.hold_alt")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        if (extraDamage != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.attack_damage_detail", fmt(extraDamage))
                    .withStyle(ChatFormatting.RED));
        }

        if (currentDamagePercent != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.attack_damage_percent_detail",
                            pct(currentDamagePercent))
                    .withStyle(ChatFormatting.RED));
        }

        if (extraAtkSpeed != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.attack_speed_detail",
                            fmtSigned(extraAtkSpeed))
                    .withStyle(ChatFormatting.BLUE));
        }

        if (atkSpeedPercent != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.attack_speed_percent_detail",
                            fmtSignedPercent(atkSpeedPercent))
                    .withStyle(ChatFormatting.BLUE));
        }

        if (moveSpeedWhileHeld != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.move_speed_while_held_detail",
                            fmtSignedPercent(moveSpeedWhileHeld))
                    .withStyle(ChatFormatting.DARK_AQUA));
        }

        if (currentCritChance != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.crit_chance_detail",
                            pct(currentCritChance))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        if (currentCritDamage != 0.0) {
            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.crit_damage_detail",
                            pct(currentCritDamage))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        var mainhandMods = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);

        double totalDmg = computeFinalAttr(
                1.0, mainhandMods, Attributes.ATTACK_DAMAGE);

        double totalSpd = computeFinalAttr(
                4.0, mainhandMods, Attributes.ATTACK_SPEED);

        double dps = totalDmg * totalSpd;

        tooltip.add(Component.translatable(
                        "tooltip.pathtoimmortals.total_attack_damage", fmt1(totalDmg))
                .withStyle(ChatFormatting.YELLOW));

        tooltip.add(Component.translatable(
                        "tooltip.pathtoimmortals.total_attack_speed", fmt1(totalSpd))
                .withStyle(ChatFormatting.YELLOW));

        tooltip.add(Component.translatable(
                        "tooltip.pathtoimmortals.est_dps", fmt1(dps))
                .withStyle(ChatFormatting.GOLD));

        if (empowerable) {
            tooltip.add(Component.empty());

            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.empowerment.bonuses")
                    .withStyle(ChatFormatting.GREEN));

            if (empowermentStats.damagePercent() != 0.0) {
                tooltip.add(Component.translatable(
                                "tooltip.pathtoimmortals.attack_damage_percent_detail",
                                pct(empowermentStats.damagePercent()))
                        .withStyle(ChatFormatting.RED));
            }

            if (empowermentStats.critChance() != 0.0) {
                tooltip.add(Component.translatable(
                                "tooltip.pathtoimmortals.crit_chance_detail",
                                pct(empowermentStats.critChance()))
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }

            if (empowermentStats.critDamage() != 0.0) {
                tooltip.add(Component.translatable(
                                "tooltip.pathtoimmortals.crit_damage_detail",
                                pct(empowermentStats.critDamage()))
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }

            tooltip.add(Component.translatable(
                            "tooltip.pathtoimmortals.empowerment.drain",
                            String.format(Locale.ROOT, "%.1f%%",
                                    empowermentStats.drainRate() * 100.0))
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    private static net.minecraft.network.chat.Component coloredLine(String s, net.minecraft.ChatFormatting color) {
        return net.minecraft.network.chat.Component.literal(s).withStyle(color);
    }
    private static String fmt(double x) {
        if (Math.abs(x - Math.rint(x)) < 1e-9) return String.valueOf((int)Math.rint(x));
        return String.format(java.util.Locale.ROOT, "%.2f", x);
    }
    private static String pct(double x) {
        return String.format(java.util.Locale.ROOT, "%.0f%%", x * 100.0);
    }
    private static String fmtSigned(double x) {
        String s = fmt(Math.abs(x));
        return (x >= 0 ? "+ " : "− ") + s; // use unicode minus for nicer look
    }
    private static String fmtSignedPercent(double x) {
        String s = String.format(java.util.Locale.ROOT, "%.0f%%", Math.abs(x) * 100.0);
        return (x >= 0 ? "+ " : "− ") + s;
    }

    // Compute final attribute value from the item's modifiers (MAINHAND),
// using a supplied base (1.0 for damage, 4.0 for attack speed).
    private static double computeFinalAttr(double base,
                                           com.google.common.collect.Multimap<net.minecraft.world.entity.ai.attributes.Attribute, net.minecraft.world.entity.ai.attributes.AttributeModifier> mods,
                                           net.minecraft.world.entity.ai.attributes.Attribute attr) {
        var coll = mods.get(attr);
        if (coll == null || coll.isEmpty()) return base;

        double add = 0.0;
        double multBase = 0.0;
        double multTotal = 0.0;

        for (var m : coll) {
            switch (m.getOperation()) {
                case ADDITION -> add += m.getAmount();
                case MULTIPLY_BASE -> multBase += m.getAmount();
                case MULTIPLY_TOTAL -> multTotal += m.getAmount();
            }
        }
        double value = (base + add) * (1.0 + multBase);
        value = value * (1.0 + multTotal);
        return value;
    }

    private static String fmt1(double x) {
        return String.format(java.util.Locale.ROOT, "%.1f", x);
    }


}
