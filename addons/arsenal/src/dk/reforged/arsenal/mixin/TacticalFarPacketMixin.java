package dk.reforged.arsenal.mixin;

import java.util.List;
import dk.reforged.arsenal.TacticalFlightMarks;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import ua.zentix.incoming.entity.StrikeProjectile;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.strike.FarFlights;

@Mixin(value=FarFlights.class,remap=false)
public abstract class TacticalFarPacketMixin {
    @WrapOperation(method="onServerTick",at=@At(value="INVOKE",target="Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private static void arsenal$mark(ServerPlayer player,CustomPacketPayload packet,CustomPacketPayload[] extra,Operation<Void> original,@Local(ordinal=0) List<StrikeProjectile> flights) {
        if(packet instanceof S2C.FarFlights far) {
            var marks=TacticalFlightMarks.forFlights(flights,far);
            if(!marks.ids().isEmpty())PacketDistributor.sendToPlayer(player,marks);
        }
        original.call(player,packet,extra);
    }
}
