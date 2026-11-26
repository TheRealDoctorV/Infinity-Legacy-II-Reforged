package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.client.NuclearReviewStyle;
import dk.reforged.arsenal.client.NuclearImpactPlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.screen.NuclearReviewScreen;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.nuclear.model.ImpactPreview;

@Mixin(value=NuclearReviewScreen.class,remap=false)
public abstract class NuclearReviewStyleMixin extends Screen {
    @Shadow @Final private S2C.NuclearReview review;
    @Shadow @Final private ImpactPreview preview;
    @Shadow private Button hold;
    @Shadow private int held;
    @Shadow private boolean holding,inputReady;
    @Shadow private void release(){throw new AssertionError();}
    @Unique private NuclearReviewStyle.KeyButton arsenal$key;
    @Unique private final NuclearImpactPlot.View arsenal$plotView=new NuclearImpactPlot.View();
    protected NuclearReviewStyleMixin(Component title){super(title);}
    @Inject(method="init",at=@At("HEAD"),cancellable=true)
    private void layout(CallbackInfo ci){
        release();inputReady=false;
        var l=NuclearReviewStyle.layout(width,height);
        arsenal$key=addRenderableWidget(new NuclearReviewStyle.KeyButton(l,()->{release();inputReady=false;}));
        hold=addRenderableWidget(new NuclearReviewStyle.ReviewButton(l,l.launchX(),l.launchW(),true,()->{},()->holding,()->held,()->arsenal$key.isArmedReady()));
        addRenderableWidget(new NuclearReviewStyle.ReviewButton(l,l.x(),140,false,this::onClose,()->false,()->0,()->true));
        addRenderableWidget(new NuclearImpactPlot.ViewButton(l,arsenal$plotView,false,this::release));
        addRenderableWidget(new NuclearImpactPlot.ViewButton(l,arsenal$plotView,true,this::release));
        ua.zentix.incoming.client.map.TerrainTiles.opened();
        setInitialFocus(arsenal$key);ci.cancel();
    }
    @Inject(method="begin",at=@At("HEAD"),cancellable=true)
    private void keyRequired(int key,CallbackInfo ci){if(arsenal$key==null||!arsenal$key.isArmedReady())ci.cancel();}
    @Inject(method="removed",at=@At("HEAD"))
    private void resetKey(CallbackInfo ci){if(arsenal$key!=null)arsenal$key.disarm();}
    @Inject(method="tick",at=@At("RETURN"))
    private void clearReleasedKey(CallbackInfo ci){if(inputReady&&arsenal$key!=null)arsenal$key.releaseKeyLatch();}
    @Inject(method="render",at=@At("HEAD"),cancellable=true)
    private void draw(GuiGraphics g,int mx,int my,float pt,CallbackInfo ci){
        NuclearReviewStyle.draw(g,width,height,review,preview,holding,held,inputReady,arsenal$key.isArmed(),arsenal$key.isArmedReady(),arsenal$plotView.full);
        super.render(g,mx,my,pt);ci.cancel();
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float partial){}
}
