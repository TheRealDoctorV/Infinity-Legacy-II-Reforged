package dk.reforged.salvage.mixin;
import com.tacz.guns.api.item.IGun;
import dk.reforged.salvage.EnemyAttachments;
import dk.reforged.salvage.EnemyWeaponPools;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets="com.stoshka.taczbandits.entity.BanditEntity",remap=false)
abstract class BanditLoadoutMixin {
    @Unique private boolean fieldSalvage$fittingsRolled;
    @Inject(method="equipBanditWeapon", at=@At("HEAD"), require=1)
    private void fieldSalvage$beginLoadout(RandomSource random, CallbackInfo ci) {
        fieldSalvage$fittingsRolled = false;
    }
    @Inject(method="tryAddAttachment", at=@At("HEAD"), cancellable=true, require=1)
    private void fieldSalvage$compatibleAttachments(ItemStack weapon, IGun gun, String requested, CallbackInfo ci) {
        if (!fieldSalvage$fittingsRolled) {
            fieldSalvage$fittingsRolled = true;
            Entity bandit = (Entity)(Object)this;
            EnemyAttachments.populate(bandit.level().registryAccess(), weapon, gun, bandit.getRandom(), false);
        }
        ci.cancel();
    }
    @ModifyArg(method="equipBanditWeapon", at=@At(value="INVOKE",
        target="Lnet/minecraft/resources/ResourceLocation;parse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;",ordinal=0),index=0,require=1)
    private String fieldSalvage$selectWeapon(String original) {
        return EnemyWeaponPools.selectBandit(original, ((Entity)(Object)this).getRandom());
    }
}
