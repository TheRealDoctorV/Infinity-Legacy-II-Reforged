package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import dk.reforged.arsenal.TacticalNuke;
import ua.zentix.incoming.strike.Loadout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import ua.zentix.incoming.strike.NuclearKeys;
@Mixin(value=NuclearKeys.class,remap=false)
public abstract class SubkilotonKeysMixin {
    @ModifyArgs(method="what",at=@At(value="INVOKE",target="Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private static void display(Args args,Loadout loadout){Object[] values=args.get(1);if(TacticalNuke.is(loadout))values[0]=TacticalNuke.name(loadout);if(values[1] instanceof Integer n&&SubkilotonYield.fractional(n))values[1]=SubkilotonYield.input(n);}
}
