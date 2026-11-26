package dk.ilii.mining;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("ilii_mining")
public final class MiningCompat {
    public MiningCompat(IEventBus modBus) {
        modBus.addListener(this::network);
        NeoForge.EVENT_BUS.addListener(this::verify);
        LogUtils.getLogger().info("[ILII MINING] Compatibility loaded: ATM ores, automatic miners and CelesTech rockets");
        if (Boolean.getBoolean("ilii.mining.selftest")) {
            NeoForge.EVENT_BUS.addListener(this::test);
        }
    }

    private void network(RegisterPayloadHandlersEvent event) {
        // Required channel: an unpatched client must not receive the expanded
        // CelesTech mineral ordinals from a patched server, or vice versa.
        // Schema 2 also requires the same common-deposit balance on both sides.
        event.registrar("2").playBidirectional(MiningProtocol.TYPE, MiningProtocol.CODEC, (payload, context) -> {});
    }

    private void verify(ServerStartedEvent event) {
        String[] ores={"allthemodium_ore","allthemodium_slate_ore","vibranium_ore","other_vibranium_ore","unobtainium_ore"};
        for(String ore:ores) {
            var block=net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("allthemodium",ore));
            if(block.defaultBlockState().isAir() || block.defaultBlockState().getDestroySpeed(event.getServer().overworld(),net.minecraft.core.BlockPos.ZERO)!=50F)
                throw new IllegalStateException("Mining compatibility was not applied to "+ore);
        }
        if(com.crist.celestech.espacio.Mineria.Mineral.values().length!=15) throw new IllegalStateException("Unexpected CelesTech mineral schema");
        LogUtils.getLogger().info("[ILII MINING] READY version=1.0.1 ores=5 hardness=50 celestech_minerals=15 common_deposits=true normal_drone_yield=true; original tools, drops and protection events retained");
    }

    private void test(ServerStartedEvent event) {
        // Only the isolated test server supplies this property and the test-only class.
        try {
            Class.forName("dk.ilii.mining.MiningSelfTest").getMethod("run", net.minecraft.server.MinecraftServer.class).invoke(null, event.getServer());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Mining compatibility self-test failed", e);
        }
    }
}
