package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.ArsenalConfig;
import dk.reforged.arsenal.CruiseAltitude;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.entity.CruiseMissileEntity;
import ua.zentix.incoming.guidance.Craft;
import ua.zentix.incoming.guidance.MissileAutopilot;

@Mixin(value = CruiseMissileEntity.class, remap = false)
public abstract class CruiseAltitudeMixin {
    @Unique private int reforged$cruiseY = 200;
    @Unique private Craft reforged$highCraft;

    @Inject(method = "launch", at = @At("HEAD"))
    private void captureAltitude(CallbackInfo ci) {
        reforged$cruiseY = ArsenalConfig.cruiseAltitude();
        reforged$highCraft = null;
    }

    @Redirect(method = "launch", at = @At(value = "INVOKE", target = "Lua/zentix/incoming/guidance/MissileAutopilot;airborneAltitude(Lnet/minecraft/world/phys/Vec3;D)D"))
    private double airborneAltitude(MissileAutopilot pilot, Vec3 target, double surface) {
        var missile = (CruiseMissileEntity)(Object)this;
        double nativeY = pilot.airborneAltitude(target, surface);
        return CruiseAltitude.applies(missile)
            ? CruiseAltitude.limit(missile.level(), Math.max(reforged$cruiseY, nativeY)) : nativeY;
    }

    @Redirect(method = "serverTick", at = @At(value = "INVOKE", target = "Lua/zentix/incoming/guidance/MissileAutopilot;fly(Lua/zentix/incoming/guidance/Craft;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Z)V"))
    private void cruise(MissileAutopilot pilot, Craft craft, Vec3 aim, Vec3 nav, boolean finalLeg) {
        var missile = (CruiseMissileEntity)(Object)this;
        if (!CruiseAltitude.applies(missile)) { pilot.fly(craft, aim, nav, finalLeg); return; }
        if (reforged$highCraft == null) reforged$highCraft = CruiseAltitude.wrap(craft, missile.level(), reforged$cruiseY);
        pilot.fly(reforged$highCraft, aim, nav, finalLeg);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveAltitude(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("reforged_cruise_altitude", reforged$cruiseY);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadAltitude(CompoundTag tag, CallbackInfo ci) {
        reforged$cruiseY = tag.contains("reforged_cruise_altitude")
            ? Math.max(-2032, Math.min(2032, tag.getInt("reforged_cruise_altitude"))) : ArsenalConfig.cruiseAltitude();
        reforged$highCraft = null;
    }
}
