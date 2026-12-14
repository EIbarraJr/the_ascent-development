package net.ejibarra.pathtoimmortals.network.packet;

import net.ejibarra.pathtoimmortals.item.empowerment.WeaponEmpowermentManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleWeaponEmpowermentPacket {
    public ToggleWeaponEmpowermentPacket() {}
    public ToggleWeaponEmpowermentPacket(FriendlyByteBuf buf) {}
    public void toBytes(FriendlyByteBuf buf) {}

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.isAlive() || player.isRemoved() || player.isSpectator()) return;
            WeaponEmpowermentManager.toggle(player);
        });
        context.setPacketHandled(true);
        return true;
    }
}
