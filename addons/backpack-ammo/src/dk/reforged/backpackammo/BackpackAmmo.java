package dk.reforged.backpackammo;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IGun;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

public final class BackpackAmmo {
    public static final int DISPLAY_LIMIT = 9999;
    public static final ResourceLocation NONE = ResourceLocation.fromNamespaceAndPath("reforged_backpack_ammo", "none");
    private BackpackAmmo() {}

    /** Snapshot the slots once per ammo operation; never search inside nested backpacks. */
    public static List<IItemHandler> carried(Player player) {
        List<IItemHandler> result = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        PlayerInventoryProvider.get().runOnBackpacks(player, (stack, inventory, identifier, slot) -> {
            var wrapper = BackpackWrapper.fromStack(stack);
            var uuid = wrapper.getContentsUuid();
            if (uuid.isPresent() && seen.add(uuid.get())) {
                result.add(new AmmoOnlyHandler(wrapper.getInventoryHandler()));
            }
            return false;
        });
        return result;
    }

    public static int count(List<IItemHandler> handlers, ItemStack gun) {
        int total = 0;
        for (var handler : handlers) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty() && stack.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gun, stack)) {
                    total += Math.min(DISPLAY_LIMIT - total, stack.getCount());
                    if (total == DISPLAY_LIMIT) return total;
                }
            }
        }
        return total;
    }

    public static ResourceLocation ammoId(ItemStack gunStack) {
        if (!(gunStack.getItem() instanceof IGun gun)) return NONE;
        return TimelessAPI.getCommonGunIndex(gun.getGunId(gunStack))
            .map(index -> index.getGunData().getAmmoId()).orElse(NONE);
    }

    /** Only TaCZ's own ammo lookups receive the extended view, not other mods' inventory access. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static Object capability(Entity entity, EntityCapability capability, Object context) {
        Object original = entity.getCapability(capability, context);
        if (capability != Capabilities.ItemHandler.ENTITY || !(entity instanceof Player player)
                || !(original instanceof IItemHandler inventory)) return original;
        List<IItemHandler> extras = player.level().isClientSide
            ? AmmoSnapshot.clientHandlers(player) : carried(player);
        return extras.isEmpty() ? inventory : new PlayerAmmoHandler(player, inventory, extras);
    }
}
