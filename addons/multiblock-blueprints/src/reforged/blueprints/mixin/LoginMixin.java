package reforged.blueprints.mixin;
import igentuman.mbtool.event.ServerEventHandler;
import igentuman.mbtool.network.SyncSingleStructurePacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import reforged.blueprints.LargeBlueprint;
@Mixin(value=ServerEventHandler.class,remap=false)
abstract class LoginMixin {
    @Redirect(method="onPlayerLoggedIn",at=@At(value="INVOKE",target="Ligentuman/mbtool/util/MultiblocksProvider;getStructures()Ljava/util/List;"))
    private static java.util.List<igentuman.mbtool.util.MultiblockStructure> reforged$negotiatedCatalog(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event){
        var models=igentuman.mbtool.util.MultiblocksProvider.getStructures();
        if(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p && !net.neoforged.neoforge.network.registration.NetworkRegistry.hasChannel(p.connection,LargeBlueprint.TYPE.id())){
            // Vanilla mbtool selects by server list index. The two large templates are appended last.
            for(int i=0;i<models.size();i++)if(LargeBlueprint.large(models.get(i).getName()))return models.subList(0,i);
        }
        return models;
    }
    @ModifyArg(method="onPlayerLoggedIn",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),index=1)
    private static CustomPacketPayload reforged$send(CustomPacketPayload packet){
        return packet instanceof SyncSingleStructurePacket p && LargeBlueprint.large(p)?new LargeBlueprint(p):packet;
    }
}

