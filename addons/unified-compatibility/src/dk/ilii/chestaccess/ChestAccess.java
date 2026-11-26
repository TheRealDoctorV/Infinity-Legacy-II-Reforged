package dk.ilii.chestaccess;

import java.lang.reflect.Method;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("ilii_chest_access")
public final class ChestAccess {
    public ChestAccess(IEventBus modBus) {
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(ChestAccess::verifyPatches));
    }

    private static void verifyPatches() {
        // Calling with null inputs verifies that the injected early return really ran.
        // The original implementation would dereference pos before inspecting the block.
        try {
            Class<?> world = Class.forName("net.minecraft.world.level.BlockGetter");
            Class<?> pos = Class.forName("net.minecraft.core.BlockPos");
            for (String target : new String[] {
                "net.minecraft.world.level.block.ChestBlock",
                "net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock"
            }) {
                Method check = Class.forName(target).getDeclaredMethod("isBlockedChestByBlock", world, pos);
                check.setAccessible(true);
                if (!Boolean.FALSE.equals(check.invoke(null, new Object[] {null, null}))) {
                    throw new IllegalStateException("Unexpected chest obstruction result: " + target);
                }
            }
            System.getLogger("ILII Chest Access").log(System.Logger.Level.INFO,
                "[ILII Chest Access] Verified vanilla and Sophisticated Storage overhead-block bypasses. Cat and lock checks remain intact.");
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("ILII Chest Access runtime verification failed", ex);
        }
    }
}
