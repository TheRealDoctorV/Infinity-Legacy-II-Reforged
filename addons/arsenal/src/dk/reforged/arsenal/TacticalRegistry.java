package dk.reforged.arsenal;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid=Arsenal.ID, bus=EventBusSubscriber.Bus.MOD)
public final class TacticalRegistry {
    public static final DeferredHolder<EntityType<?>,EntityType<TacticalIcbmEntity>> ICBM =
        DeferredHolder.create(Registries.ENTITY_TYPE,Arsenal.id("tactical_icbm"));

    public static boolean tactical(double yieldKt) { return yieldKt > 0 && yieldKt < 1; }

    @SubscribeEvent public static void entities(RegisterEvent event) {
        event.register(Registries.ENTITY_TYPE, helper -> helper.register(Arsenal.id("tactical_icbm"),
            EntityType.Builder.<TacticalIcbmEntity>of(TacticalIcbmEntity::new, MobCategory.MISC)
                .sized(2,2).clientTrackingRange(32).updateInterval(1).fireImmune().noSummon()
                .build(Arsenal.ID+":tactical_icbm")));
    }
    @SubscribeEvent public static void packets(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TacticalFlightMarks.TYPE, TacticalFlightMarks.CODEC,
            (packet, context) -> dk.reforged.arsenal.client.TacticalVisuals.mark(packet.ids()));
    }
}
