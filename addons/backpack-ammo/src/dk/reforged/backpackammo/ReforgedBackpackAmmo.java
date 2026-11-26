package dk.reforged.backpackammo;

import com.tacz.guns.api.item.IGun;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("reforged_backpack_ammo")
public final class ReforgedBackpackAmmo {
    private static final Map<ServerPlayer, AmmoSnapshot> sent = new WeakHashMap<>();
    public ReforgedBackpackAmmo(IEventBus modBus) {
        modBus.addListener(ReforgedBackpackAmmo::network);
        NeoForge.EVENT_BUS.addListener(ReforgedBackpackAmmo::tick);
    }
    private static void network(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(AmmoSnapshot.TYPE, AmmoSnapshot.CODEC,
            (payload, context) -> context.enqueueWork(() -> AmmoSnapshot.accept(context.player(), payload)));
    }
    private static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 5 != 0) return;
        ItemStack gunStack = player.getMainHandItem();
        AmmoSnapshot snapshot;
        if (gunStack.getItem() instanceof IGun gun && !gun.useDummyAmmo(gunStack) && !player.isCreative()) {
            snapshot = new AmmoSnapshot(BackpackAmmo.ammoId(gunStack), BackpackAmmo.count(BackpackAmmo.carried(player), gunStack));
        } else snapshot = new AmmoSnapshot(BackpackAmmo.NONE, 0);
        if (!snapshot.equals(sent.get(player)) || player.tickCount % 20 == 0) {
            sent.put(player, snapshot);
            PacketDistributor.sendToPlayer(player, snapshot);
        }
    }
}
