package dk.reforged.arsenal.mixin;
import java.util.*;
import ua.zentix.incoming.strike.WeaponType;
import dk.reforged.arsenal.MissileSpecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=WeaponType.class,remap=false)
public abstract class WeaponTypeMixin {
    @Inject(method="menu",at=@At("RETURN"),cancellable=true)
    private static void menu(CallbackInfoReturnable<List<WeaponType>> cir){
        var list=new ArrayList<>(cir.getReturnValue());for(int i=0;i<MissileSpecs.COUNT;i++)list.add(MissileSpecs.weapon(i));cir.setReturnValue(List.copyOf(list));
    }
    @Inject(method="parse",at=@At("HEAD"),cancellable=true)
    private static void parse(String name,CallbackInfoReturnable<WeaponType> cir){
        for(int i=0;i<MissileSpecs.COUNT;i++){var w=MissileSpecs.weapon(i);if(w.getSerializedName().equals(name)){cir.setReturnValue(w);return;}}
    }
}
