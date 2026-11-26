package dk.reforged.arsenal.client;

import dk.reforged.arsenal.*;
import java.util.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.client.render.*;
import ua.zentix.incoming.strike.WeaponType;

@EventBusSubscriber(modid=Arsenal.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class ArsenalClient {
    private static final Map<Integer,ClientWeaponSpec> SPECS=new HashMap<>();
    public static WeaponModels.Look model(int i){
        return FieldModels.model(i);
    }
    public static ClientWeaponSpec spec(WeaponType weapon){
        return SPECS.computeIfAbsent(weapon.id(),id->FieldModels.spec(id-6));
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event){
        for(int i=0;i<MissileSpecs.COUNT;i++){final int v=i;event.registerEntityRenderer(Arsenal.MISSILES.get(i).get(),ctx->new StrikeProjectileRenderer<>(ctx,model(v)));}
        event.registerEntityRenderer(Arsenal.SATELLITE.get(),SatelliteRenderer::new);
        event.registerEntityRenderer(Arsenal.CHARGE.get(),ctx->new StrikeProjectileRenderer<>(ctx,FieldModels.charge()));
    }
}
