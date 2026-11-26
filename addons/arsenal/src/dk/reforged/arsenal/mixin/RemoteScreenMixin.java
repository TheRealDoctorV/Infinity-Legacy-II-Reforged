package dk.reforged.arsenal.mixin;
import java.util.List;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ua.zentix.incoming.client.screen.RemoteScreen;

@Mixin(value=RemoteScreen.class,remap=false)
public abstract class RemoteScreenMixin {
    @Shadow private void row(List<?> cells,int x0){throw new AssertionError();}
    @ModifyConstant(method="init",constant=@Constant(intValue=204))
    private int reforged$height(int old){return old+22;}
    @ModifyConstant(method="init",constant=@Constant(intValue=22,ordinal=2))
    private int reforged$controls(int old){return old+22;}
    @ModifyConstant(method="render",constant=@Constant(intValue=44))
    private int reforged$description(int old){return old+22;}
    @Inject(method="row",at=@At("HEAD"),cancellable=true)
    private void reforged$rows(List<?> cells,int x0,CallbackInfo ci){
        if(cells.size()!=10)return;
        row(cells.subList(0,6),x0);
        for(Object cell:cells.subList(6,10)){
            var button=((CellAccessor)cell).reforged$button();button.setY(button.getY()+22);
        }
        row(cells.subList(6,10),x0);ci.cancel();
    }
}
