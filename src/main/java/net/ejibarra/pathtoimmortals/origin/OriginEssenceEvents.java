package net.ejibarra.pathtoimmortals.origin;

import com.mojang.logging.LogUtils;
import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.network.ModMessages;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = PathToImmortals.MOD_ID)
public class OriginEssenceEvents {
    private static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        event.getOriginal().reviveCaps();

        try {
            OriginEssence oldCap = event.getOriginal()
                    .getCapability(OriginEssenceCapability.ORIGIN_ESSENCE)
                    .orElse(null);

            OriginEssence newCap = player
                    .getCapability(OriginEssenceCapability.ORIGIN_ESSENCE)
                    .orElse(null);

            if (oldCap == null || newCap == null) {
                LOGGER.warn("Unable to copy Origin Essence for {}: old={}, new={}",
                        player.getName().getString(),
                        oldCap != null,
                        newCap != null);
                return;
            }

            newCap.copyFrom(oldCap);
        } finally {
            event.getOriginal().invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncPlayer(player);
        }
    }

    private static void syncPlayer(ServerPlayer player) {
        if (player.isRemoved()) return;

        player.getCapability(OriginEssenceCapability.ORIGIN_ESSENCE)
                .ifPresent(cap -> ModMessages.syncOriginEssence(player, cap));
    }

}
