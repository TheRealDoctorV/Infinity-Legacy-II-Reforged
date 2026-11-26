package dk.ilii.earth.mixin;

import baguchan.earthmobsmod.entity.MelonGolem;
import baguchan.earthmobsmod.registry.ModBlocks;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientPhysicsWorld;
import dk.ilii.earth.MelonAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value=ClientRagdoll.class,remap=false)
public abstract class EarthRagdollState implements MelonAppearance {
    @Unique private BlockState earth$melon;
    @Inject(method="<init>", at=@At("RETURN"))
    private void earth$snapshot(ClientRagdoll.SpawnData data, ClientPhysicsWorld world, CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null && "earthmobsmod:melon_golem".equals(data.mobType)
                && level.getEntity(data.originalEntityId) instanceof MelonGolem golem && golem.hasMelon()) {
            earth$melon = (golem.isAggressive() ? ModBlocks.CARVED_MELON_SHOOT : ModBlocks.CARVED_MELON).get().defaultBlockState();
        }
    }
    @Override public BlockState earth$getHead() { return earth$melon; }
}
