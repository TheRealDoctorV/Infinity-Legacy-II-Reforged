package dk.ilii.compat;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod("ilii_compat")
public final class LegacyCompat {
    public LegacyCompat(IEventBus bus) {
        bus.addListener(net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent.class,event -> event.enqueueWork(AccelerationCompat::register));
        bus.addListener(FMLCommonSetupEvent.class,event -> event.enqueueWork(LegacyCompat::verify));
        LogUtils.getLogger().info("[ILII COMPAT] Unified compatibility 1.0.4 loaded; upstream mod files remain original.");
    }
    private static void verify() {
        try {
            Class<?> menu=Class.forName("appeng.menu.implementations.PatternProviderMenu");
            boolean relocated=dk.ilii.compat.ce.EssentiaSlotGuard.class.isAssignableFrom(menu);
            String ce=ModList.get().getModContainerById("thaumicenergistics_ce").orElseThrow().getModInfo().getVersion().toString();
            if(ce.equals("2.7.5.5") && !relocated)
                throw new IllegalStateException("CE 2.7.5.5 guard was not relocated; check unified compatibility installation.");
            LogUtils.getLogger().info("[ILII COMPAT] READY CE={} slot_guard_relocated={} ME_Soul_Card={}; mining and chest modules retain their original IDs and network schema.",ce,relocated,ModList.get().isLoaded("mesoulcard"));
        } catch(ReflectiveOperationException ex) {
            throw new IllegalStateException("ILII compatibility runtime check failed",ex);
        }
    }
}
