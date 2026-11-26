package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ua.zentix.incoming.IncomingConfig;
import ua.zentix.incoming.client.screen.*;
import ua.zentix.incoming.nuclear.model.ImpactPreview;
@Mixin(value=MapScreen.class,remap=false)
public abstract class SubkilotonMapMixin {
    @Shadow @Final private RemoteScreen remote;
    @Shadow private ImpactPreview preview;
    @Inject(method="preview",at=@At("HEAD"),cancellable=true)
    private void fractionalPreview(CallbackInfoReturnable<ImpactPreview> cir){
        var loadout=((RemoteAccess)remote).arsenal$loadout();if(!SubkilotonYield.fractional(loadout.nuke().yieldKt()))return;
        var level=Minecraft.getInstance().level;
        double visibility=level!=null&&level.isThundering()?1000:level!=null&&level.isRaining()?5000:20000;
        double kt=SubkilotonYield.kt(loadout.nuke().yieldKt()),scale=IncomingConfig.SERVER.effectsScale();
        boolean air=loadout.weapon().spec().warhead().chooseBurst()&&loadout.nuke().airBurst();
        if(preview==null||preview.yieldKt()!=kt||preview.air()!=air||preview.visibility()!=visibility||preview.scale()!=scale)
            preview=ImpactPreview.of(kt,air,visibility,scale);
        cir.setReturnValue(preview);
    }
}
