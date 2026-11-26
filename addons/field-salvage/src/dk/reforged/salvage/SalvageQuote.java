package dk.reforged.salvage;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.FeedType;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.util.VirtualOemAttachment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.apache.commons.lang3.math.Fraction;
import java.util.*;

record SalvageQuote(boolean valid, List<ItemStack> returns, CompoundTag credit) {
    static final SalvageQuote EMPTY=new SalvageQuote(false,List.of(),new CompoundTag());
    private static final String CREDIT="field_salvage_material_credit";
    private static final Fraction RATE=Fraction.getFraction(2,5);

    static boolean accepts(ItemStack stack) {
        return stack.getItem() instanceof IGun || stack.getItem() instanceof IAttachment part && !virtual(stack,part);
    }
    private static boolean virtual(ItemStack stack, IAttachment part) {
        return VirtualOemAttachment.isMarked(stack) || VirtualOemAttachment.isBuiltinAttachment(part.getAttachmentId(stack));
    }
    static CompoundTag balance(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(CREDIT);
    }
    void saveCredit(Player player) {
        var root=player.getPersistentData();
        var persisted=root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(CREDIT,credit);
        root.put(Player.PERSISTED_NBT_TAG,persisted);
    }
    static SalvageQuote calculate(ItemStack stack,Player player,MaterialPrices prices) {
        if (!accepts(stack) || stack.getCount()!=1) return EMPTY;
        var costs=prices.price(MaterialPrices.Model.of(stack));
        if (costs.isEmpty()) return EMPTY;
        var lookup=player.registryAccess();
        List<ItemStack> result=new ArrayList<>();
        var remaining=balance(player).copy();
        for (var line:costs.entrySet()) {
            var unit=line.getKey().stack();
            String key=unit.getComponentsPatch().isEmpty() ? BuiltInRegistries.ITEM.getKey(unit.getItem()).toString() : unit.save(lookup).toString();
            int[] saved=remaining.getIntArray(key);
            var prior=saved.length==2 && saved[1]>0 ? Fraction.getFraction(saved[0],saved[1]) : Fraction.ZERO;
            // Carry credit earned before the pack switched the workshop recipes to AllTheOres steel.
            if (key.equals("alltheores:steel_ingot") && remaining.contains("mekanism:ingot_steel")) {
                int[] oldSteel=remaining.getIntArray("mekanism:ingot_steel");
                if (oldSteel.length==2 && oldSteel[1]>0) prior=prior.add(Fraction.getFraction(oldSteel[0],oldSteel[1]));
                remaining.remove("mekanism:ingot_steel");
            }
            var exact=line.getValue().multiplyBy(RATE).add(prior);
            var rest=Fraction.getReducedFraction(exact.getProperNumerator(),exact.getDenominator());
            if (rest.getNumerator()==0) remaining.remove(key);
            else remaining.putIntArray(key,new int[]{rest.getNumerator(),rest.getDenominator()});
            for (int count=exact.getProperWhole(); count>0; count-=unit.getMaxStackSize())
                result.add(unit.copyWithCount(Math.min(count,unit.getMaxStackSize())));
        }
        if (stack.getItem() instanceof IGun gun) {
            if (!addLoadedAmmo(result, gun, stack, player)) return EMPTY;
            var tags=stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag();
            for (var type:AttachmentType.values()) {
                var key="Attachment"+type.name();
                if (!tags.contains(key)) continue;
                if (!tags.contains(key,10)) return EMPTY;
                var stored=tags.getCompound(key);
                if (stored.isEmpty()) continue;
                var attachment=ItemStack.parse(lookup,stored).orElse(ItemStack.EMPTY);
                if (!(attachment.getItem() instanceof IAttachment part) || attachment.getCount()!=1) return EMPTY;
                if (!virtual(attachment,part)) result.add(attachment);
            }
        }
        return new SalvageQuote(true,List.copyOf(result),remaining);
    }

    private static boolean addLoadedAmmo(List<ItemStack> result, IGun gun, ItemStack weapon, Player player) {
        var index = TimelessAPI.getCommonGunIndex(gun.getGunId(weapon));
        if (index.isEmpty()) return false;
        var data = index.get().getGunData();
        var feed = data.getReloadData();
        if (feed.getType() == FeedType.FUEL || feed.isInfinite()) return true;

        // An inventory-fed gun draws its reserve directly from the player. Only a chambered round is on the gun.
        long rounds = gun.useInventoryAmmo(weapon) ? 0 : Math.max(0, gun.getCurrentAmmoCount(weapon));
        if (data.getBolt() != Bolt.OPEN_BOLT && gun.hasBulletInBarrel(weapon)) rounds++;
        if (rounds == 0) return true;

        var ammoId = data.getAmmoId();
        var ammo = TimelessAPI.getCommonAmmoIndex(ammoId);
        if (ammo.isEmpty()) return false;
        var cartridge = AmmoItemBuilder.create().setId(ammoId).setCount(1).build();
        int stackSize = Math.min(ammo.get().getStackSize(), player.getInventory().getMaxStackSize(cartridge));
        if (stackSize <= 0 || rounds > (long) stackSize * player.getInventory().items.size()) return false;
        while (rounds > 0) {
            int count = (int) Math.min(rounds, stackSize);
            result.add(cartridge.copyWithCount(count));
            rounds -= count;
        }
        return true;
    }
}
