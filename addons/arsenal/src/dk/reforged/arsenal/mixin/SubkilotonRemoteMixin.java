package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import dk.reforged.arsenal.TacticalNuke;
import ua.zentix.incoming.strike.Loadout;
import org.spongepowered.asm.mixin.Shadow;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.screen.RemoteScreen;
@Mixin(value=RemoteScreen.class,remap=false)
public abstract class SubkilotonRemoteMixin {
    @Shadow private Loadout loadout;
    @Redirect(method="lambda$init$4",at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/model/ImpactPreview;parseYield(Ljava/lang/String;I)Ljava/util/OptionalInt;"))
    private OptionalInt range(String text,int cap){return TacticalNuke.parse(text,cap,TacticalNuke.is(loadout));}
    @Redirect(method="init",at=@At(value="INVOKE",target="Ljava/lang/Integer;toString(I)Ljava/lang/String;"))
    private String display(int value){return SubkilotonYield.input(value);}
    @Redirect(method="init",at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/EditBox;setFilter(Ljava/util/function/Predicate;)V"))
    private void input(EditBox box,Predicate<String> old){box.setFilter(SubkilotonYield::editable);}
}
