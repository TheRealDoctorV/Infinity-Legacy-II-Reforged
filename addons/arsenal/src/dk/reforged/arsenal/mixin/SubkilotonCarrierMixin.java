package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.entity.CruiseMissileEntity;
import ua.zentix.incoming.entity.BunkerBusterEntity;
@Mixin(value={CruiseMissileEntity.class,BunkerBusterEntity.class},remap=false)
public abstract class SubkilotonCarrierMixin {
    @ModifyArg(method="impact",at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/NuclearWarhead;detonate(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;DZLjava/util/UUID;)Lua/zentix/incoming/nuclear/Detonation;"),index=2)
    private double physicalYield(double encoded){return SubkilotonYield.loadoutArgument(encoded);}
}
