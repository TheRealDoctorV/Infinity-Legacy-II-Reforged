package dk.reforged.arsenal.client;

import java.util.List;
import dk.reforged.arsenal.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ua.zentix.incoming.client.ClientWeaponSpec;
import ua.zentix.incoming.client.render.*;

@EventBusSubscriber(modid=Arsenal.ID,bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class TacticalModels {
    private static final WeaponModels.Look LOOK=(flight,pose,parts)->parts.part(mesh(),pose,flight.coarse);
    public static WeaponModels.Mesh mesh(){return WeaponModels.Mesh.valueOf("REFORGED_TACTICAL");}
    public static WeaponModels.Look look(){return LOOK;}
    private static final class Holder {
        static final ClientWeaponSpec SPEC=create();
        private static ClientWeaponSpec create() {
            var original=ClientWeaponSpec.NUKE;var body=original.airframe();var far=body.far();
            var compact=new ClientWeaponSpec.ClientAirframe(LOOK,body.layers(),List.of(new ClientWeaponSpec.At(0,0,-1.9)),
                body.boosterNozzle(),body.boosterSmoke(),new ClientWeaponSpec.FarLook(4.2,3.0,0x707853,far.ignition(),far.boost(),far.cruise(),far.terminal()));
            return new ClientWeaponSpec(compact,original.payload(),original.booster(),original.launch(),original.separates(),original.spent(),original.explosive(),original.ceilingLufs());
        }
    }
    public static ClientWeaponSpec spec(){return Holder.SPEC;}
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(TacticalRegistry.ICBM.get(),ctx->new StrikeProjectileRenderer<>(ctx,LOOK));
    }
}
