package dk.reforged.arsenal.mixin;
import java.util.*;
import dk.reforged.arsenal.FlightOptions;
import dk.reforged.arsenal.OrbitalOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import ua.zentix.incoming.strike.*;
import ua.zentix.incoming.target.Target;
@Mixin(targets="ua.zentix.incoming.strike.SalvoData$Salvo",remap=false)
public abstract class SalvoOptionsMixin {
    @Unique private OrbitalOptions arsenal$orbital=OrbitalOptions.DEFAULT;
    @Unique private FlightOptions arsenal$options=FlightOptions.DEFAULT;
    @Inject(method="<init>",at=@At("RETURN")) private void capture(CallbackInfo ci){arsenal$options=FlightOptions.CONTEXT.get();arsenal$orbital=OrbitalOptions.CONTEXT.get();}
    @Redirect(method="fire",at=@At(value="INVOKE",target="Lua/zentix/incoming/strike/StrikeService;launch(Lnet/minecraft/server/level/ServerLevel;Lua/zentix/incoming/strike/WeaponType;Lua/zentix/incoming/target/Target;Lnet/minecraft/world/phys/Vec3;FLjava/util/UUID;ZLua/zentix/incoming/strike/Loadout$Nuke;Lua/zentix/incoming/strike/Waypoints;Lua/zentix/incoming/strike/LaunchOrigin;D)Lua/zentix/incoming/strike/StrikeService$Result;"))
    private StrikeService.Result launch(ServerLevel level,WeaponType weapon,Target target,Vec3 point,float yaw,UUID owner,boolean siren,Loadout.Nuke nuke,Waypoints via,LaunchOrigin from,double lane){
        var before=FlightOptions.CONTEXT.get();var orbitalBefore=OrbitalOptions.CONTEXT.get();try{FlightOptions.CONTEXT.set(arsenal$options);OrbitalOptions.CONTEXT.set(arsenal$orbital);return StrikeService.launch(level,weapon,target,point,yaw,owner,siren,nuke,via,from,lane);}finally{FlightOptions.CONTEXT.set(before);OrbitalOptions.CONTEXT.set(orbitalBefore);}
    }
    @Inject(method="save",at=@At("RETURN")) private void save(CallbackInfoReturnable<CompoundTag> ci){ci.getReturnValue().put("reforged_flight",arsenal$options.save());ci.getReturnValue().put("reforged_orbital",arsenal$orbital.save());}
    @Inject(method="load",at=@At("RETURN")) private static void load(CompoundTag tag,CallbackInfoReturnable<Optional<?>> ci){ci.getReturnValue().ifPresent(s->{((SalvoOptionsMixin)s).arsenal$options=FlightOptions.load(tag.getCompound("reforged_flight"));((SalvoOptionsMixin)s).arsenal$orbital=OrbitalOptions.load(tag.getCompound("reforged_orbital"));});}
}
