package dk.ilii.earth.mixin;

import baguchan.earthmobsmod.registry.ModBlocks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientRagdollRenderer;
import dk.ilii.earth.MelonAppearance;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value=ClientRagdollRenderer.class,remap=false)
public abstract class EarthLayerMixin {
    @WrapOperation(method="renderQuadruped",at=@At(value="INVOKE",target="Ljava/lang/String;contains(Ljava/lang/CharSequence;)Z"))
    private static boolean earth$flowerCow(String type, CharSequence feature, Operation<Boolean> original) {
        return original.call(type,feature) || ("mooshroom".contentEquals(feature)
                && (type.equals("earthmobsmod:moobloom") || type.equals("earthmobsmod:moolip")));
    }
    @ModifyExpressionValue(method="renderMooshroomMushrooms",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/Block;defaultBlockState()Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState earth$flower(BlockState original, @Local(argsOnly=true) ClientRagdoll rag) {
        return switch (rag.getMobType()) {
            case "earthmobsmod:moobloom" -> ModBlocks.BUTTERCUP.get().defaultBlockState();
            case "earthmobsmod:moolip" -> ModBlocks.PINK_DAISY.get().defaultBlockState();
            default -> original;
        };
    }
    @WrapOperation(method="renderSnowGolem",at=@At(value="INVOKE",target="Lcom/raiiiden/ragdollified/client/ClientRagdoll;wasSheared()Z"))
    private static boolean earth$hasHead(ClientRagdoll rag, Operation<Boolean> original) {
        if ("earthmobsmod:melon_golem".equals(rag.getMobType())) return ((MelonAppearance)rag).earth$getHead()!=null;
        return original.call(rag);
    }
    @ModifyExpressionValue(method="renderSnowGolem",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/Block;defaultBlockState()Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState earth$melon(BlockState original, @Local(argsOnly=true) ClientRagdoll rag) {
        var melon=((MelonAppearance)rag).earth$getHead();
        return melon==null ? original : melon;
    }
}
