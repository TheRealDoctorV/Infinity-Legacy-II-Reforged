package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ua.zentix.incoming.client.nuclear.NukeHud;
import ua.zentix.incoming.net.S2C;
@Mixin(value=NukeHud.class,remap=false)
public abstract class SubkilotonHudMixin {
    // The third varargs translatable call is the owner's countdown, after arming/ETA.
    @ModifyArgs(method="render",at=@At(value="INVOKE",target="Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;",ordinal=2))
    private static void countdown(Args args,@Local S2C.NukeWarning warning){
        if(warning.yieldKt()<1){Object[] values=args.get(1);values[1]=SubkilotonYield.number(warning.yieldKt());args.set(0,"reforged_arsenal.tactical_nuke.countdown");}
    }
}
