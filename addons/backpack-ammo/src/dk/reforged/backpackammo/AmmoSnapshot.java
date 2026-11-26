package dk.reforged.backpackammo;

import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import java.util.List;
import java.lang.ref.WeakReference;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Server-authoritative count avoids needing the player to open the backpack to sync its contents. */
public record AmmoSnapshot(ResourceLocation ammoId, int count) implements CustomPacketPayload {
    public static final Type<AmmoSnapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("reforged_backpack_ammo", "count"));
    public static final StreamCodec<RegistryFriendlyByteBuf, AmmoSnapshot> CODEC = new StreamCodec<>() {
        public AmmoSnapshot decode(RegistryFriendlyByteBuf buffer) { return new AmmoSnapshot(buffer.readResourceLocation(), buffer.readVarInt()); }
        public void encode(RegistryFriendlyByteBuf buffer, AmmoSnapshot value) { buffer.writeResourceLocation(value.ammoId); buffer.writeVarInt(value.count); }
    };
    public Type<AmmoSnapshot> type() { return TYPE; }
    private static WeakReference<Player> owner = new WeakReference<>(null);
    private static AmmoSnapshot latest;
    private static long expires;
    public static void accept(Player player, AmmoSnapshot snapshot) {
        owner = new WeakReference<>(player);
        latest = new AmmoSnapshot(snapshot.ammoId, Math.clamp(snapshot.count, 0, BackpackAmmo.DISPLAY_LIMIT));
        expires = System.nanoTime() + 3_000_000_000L;
    }
    private static boolean valid(Player player) { return owner.get() == player && latest != null && System.nanoTime() < expires; }
    public static int countFor(Player player, ItemStack gun) {
        return valid(player) && latest.ammoId.equals(BackpackAmmo.ammoId(gun)) ? latest.count : 0;
    }
    public static List<IItemHandler> clientHandlers(Player player) {
        if (!valid(player) || latest.count <= 0) return List.of();
        ItemStack display = AmmoItemBuilder.create().setId(latest.ammoId).setCount(latest.count).build();
        return List.of(new IItemHandler() {
            public int getSlots() { return 1; }
            public ItemStack getStackInSlot(int slot) { return display; }
            public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
            public int getSlotLimit(int slot) { return BackpackAmmo.DISPLAY_LIMIT; }
            public boolean isItemValid(int slot, ItemStack stack) { return false; }
        });
    }
}
