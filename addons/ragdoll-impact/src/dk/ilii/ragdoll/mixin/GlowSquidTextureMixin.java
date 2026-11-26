package dk.ilii.ragdoll.mixin;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientRagdollRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=ClientRagdollRenderer.class, remap=false)
public abstract class GlowSquidTextureMixin {
    // Upgrade Aquatic intentionally returns missingno: its live render layer supplies
    // an atlas. That atlas cannot be used with the vanilla ragdoll mesh's UVs.
    @Inject(method="getMobTexture", at=@At("RETURN"), cancellable=true)
    private static void ilii$realSquidTexture(ClientRagdoll rag, CallbackInfoReturnable<ResourceLocation> cir) {
        if ("minecraft:glow_squid".equals(rag.getMobType()))
            cir.setReturnValue(ResourceLocation.withDefaultNamespace("textures/entity/squid/glow_squid.png"));
    }
}
