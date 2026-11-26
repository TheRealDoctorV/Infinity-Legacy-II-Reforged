package dk.reforged.mfm.mixin;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.infusion.*;
import dk.reforged.mfm.MatrixAutomationBridge;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BlockEntityInfusionMatrix.class, remap = false)
public abstract class InfusionMatrixAutomationMixin implements MatrixAutomationBridge {
    @Shadow private boolean active;
    @Shadow private InfusionCraftJob job;
    @Shadow private float stability;
    @Shadow @Final private EssentiaSources essentiaSources;
    @Shadow private MatrixEnvironment environment(ServerLevel level) { throw new AssertionError(); }
    @Shadow private InfusionInput stagedInput(ServerLevel level, MatrixEnvironment environment) { throw new AssertionError(); }
    @Shadow private static AspectList scaledCost(MatrixEnvironment environment, AspectList cost) { throw new AssertionError(); }
    @Shadow private void drainEssentiaCycle(ServerLevel level, int countDelay) { throw new AssertionError(); }
    @Shadow private boolean catalystStillPresent(ServerLevel level) { throw new AssertionError(); }
    @Unique private boolean reforgedMfm$commissionedJob;

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void reforgedMfm$saveOwnership(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        if (reforgedMfm$commissionedJob && job != null) tag.putBoolean("reforged_mfm_commissioned_job", true);
    }
    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void reforgedMfm$loadOwnership(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
        reforgedMfm$commissionedJob = job != null && tag.getBoolean("reforged_mfm_commissioned_job");
    }
    @Inject(method = "tryStartCraft", at = @At("RETURN"))
    private void reforgedMfm$manualStart(ServerLevel level, net.minecraft.world.entity.player.Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) reforgedMfm$commissionedJob = false;
    }
    @Inject(method = {"finishCraft", "failCraft"}, at = @At("HEAD"))
    private void reforgedMfm$endOwnership(ServerLevel level, CallbackInfo ci) { reforgedMfm$commissionedJob = false; }

    @Inject(method = "craftCycle", at = @At("HEAD"), cancellable = true)
    private void reforgedMfm$safeEssentiaWait(ServerLevel level, MatrixEnvironment environment, int countDelay, CallbackInfo ci) {
        if (!reforgedMfm$commissionedJob || job == null || job.essentia().isEmpty() || !catalystStillPresent(level)) return;
        // Continue the native aspect extraction/animation, but pause instability while funding
        // this controller-owned job. Missing network power or essentia must never eat inputs.
        float previousStability = stability;
        drainEssentiaCycle(level, countDelay);
        stability = previousStability;
        ci.cancel();
    }

    @Override public boolean reforgedMfm$startCommissionedJob(InfusionJobRecipe recipe, UUID owner) {
        var matrix = (BlockEntityInfusionMatrix)(Object)this;
        if (!(matrix.getLevel() instanceof ServerLevel level) || !level.getServer().isSameThread()
                || job != null || !MatrixEnvironment.validLocation(level, matrix.getBlockPos())) return false;
        matrix.refreshSurroundings();
        var env = environment(level);
        var input = stagedInput(level, env);
        if (!recipe.matches(input, level)) return false;
        var ingredients = recipe.jobComponents(input);
        if (ingredients == null || ingredients.isEmpty()) return false;
        var result = recipe.jobResult(input, level.getRandom(), level.registryAccess());
        if (result.isEmpty()) return false;
        var cost = scaledCost(env, recipe.jobEssentia(input));
        // Identical native job data to tryStartCraft, with the commissioning player's UUID.
        // Research was verified by that real player before this controller became armed.
        job = new InfusionCraftJob(ingredients, cost, result, input.catalyst().copyWithCount(1),
                recipe.jobInstability(input), Optional.of(owner), cost);
        reforgedMfm$commissionedJob = true;
        active = true;
        essentiaSources.invalidate();
        matrix.setChanged();
        level.sendBlockUpdated(matrix.getBlockPos(), matrix.getBlockState(), matrix.getBlockState(), 3);
        level.playSound(null, matrix.getBlockPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.5F, 1.0F);
        return true;
    }
}
