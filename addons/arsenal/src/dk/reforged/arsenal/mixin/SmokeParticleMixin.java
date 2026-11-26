package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.SmokeControl;
import dk.reforged.arsenal.ArsenalConfig;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.fx.particle.*;
@Mixin(value=FxParticle.class,remap=false)
public abstract class SmokeParticleMixin {
    @Shadow private FxBudget budget;
    @Shadow private double x;
    @Shadow private double y;
    @Shadow private double z;
    @Shadow private boolean dead;
    @Shadow private int life;
    @Shadow private int fadeAfter;
    @Shadow private int age;
    @Shadow private float aCol;
    @Unique private int reforged$originalLife;
    @Unique private int reforged$originalFade;
    @Unique private boolean reforged$smoke(){return budget==FxBudget.CLOUD||budget==FxBudget.GROUND||budget==FxBudget.ASH;}
    @Inject(method="init",at=@At("RETURN"))
    private void reforged$shorter(CallbackInfo ci){
        reforged$originalLife=life;reforged$originalFade=fadeAfter;
        reforged$refresh();
    }
    @Unique private void reforged$refresh(){
        if(!reforged$smoke())return;
        int max=ArsenalConfig.smokeTicks();
        life=Math.min(reforged$originalLife,max);
        // fadeAfter is the native fade-IN delay, not the fade-out start.
        fadeAfter=Math.min(reforged$originalFade,(int)(life*.2));
        if(max==0||age>=life)dead=true;
    }
    @Inject(method="tick",at=@At("HEAD"))
    private void reforged$liveDuration(CallbackInfo ci){reforged$refresh();}
    @Inject(method="update",at=@At("RETURN"))
    private void reforged$smoothFade(float partial,CallbackInfo ci){
        if(reforged$smoke())aCol*=(float)SmokeControl.opacity(age+(double)partial,life);
    }
    @Inject(method="emit",at=@At("HEAD"),cancellable=true)
    private void reforged$hidden(CallbackInfo ci){
        reforged$refresh();
        if(reforged$smoke()&&(dead||SmokeControl.suppressed(x,y,z))){dead=true;ci.cancel();}
    }
}
