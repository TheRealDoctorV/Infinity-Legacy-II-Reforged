package dk.reforged.salvage.mixin;
import com.tacz.guns.api.item.IGun;
import dk.reforged.salvage.EnemyAttachments;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net.nekoyuni.SimpleEnemyMod.entity.equipment.RuWeaponEquipper",
    "net.nekoyuni.SimpleEnemyMod.entity.equipment.UsWeaponEquipper",
    "net.nekoyuni.SimpleEnemyMod.entity.equipment.PmcUnitWeaponEquipper"},remap=false)
abstract class SoldierLoadoutMixin {
    @Inject(method="equipRandomGun",at=@At("RETURN"),require=1)
    private static void fieldSalvage$variedFittings(LivingEntity entity, RandomSource random, CallbackInfo ci) {
        var weapon = entity.getMainHandItem();
        IGun gun = IGun.getIGunOrNull(weapon);
        if (gun != null)
            EnemyAttachments.populate(entity.level().registryAccess(), weapon, gun, random, true);
    }
}
