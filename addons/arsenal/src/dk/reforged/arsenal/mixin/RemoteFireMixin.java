package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.TestFlightClient;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.screen.RemoteScreen;
import ua.zentix.incoming.net.C2S;
@Mixin(value=RemoteScreen.class,remap=false)
public abstract class RemoteFireMixin {
    @Redirect(method="fire",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private void send(CustomPacketPayload packet,CustomPacketPayload[] rest){
        if(packet instanceof C2S.Fire fire&&TestFlightClient.fire(fire))return;
        PacketDistributor.sendToServer(packet,rest);
    }
}
