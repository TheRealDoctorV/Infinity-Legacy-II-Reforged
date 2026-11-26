package dk.reforged.arsenal.mixin;
import dk.reforged.arsenal.SubkilotonYield;
import dk.reforged.arsenal.TacticalNuke;
import ua.zentix.incoming.net.S2C;
import ua.zentix.incoming.strike.WeaponType;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import ua.zentix.incoming.client.screen.NuclearReviewScreen;
@Mixin(value=NuclearReviewScreen.class,remap=false)
public abstract class SubkilotonReviewMixin {
    @Shadow @Final private S2C.NuclearReview review;
    @Redirect(method={"render","getNarrationMessage"},at=@At(value="INVOKE",target="Lua/zentix/incoming/strike/WeaponType;displayName()Lnet/minecraft/network/chat/Component;"))
    private Component name(WeaponType weapon){return TacticalNuke.name(review.order().loadout());}
    @ModifyArg(method="<init>",at=@At(value="INVOKE",target="Lua/zentix/incoming/nuclear/model/ImpactPreview;of(DZDD)Lua/zentix/incoming/nuclear/model/ImpactPreview;"),index=0)
    private double preview(double encoded){return SubkilotonYield.loadoutArgument(encoded);}
}
