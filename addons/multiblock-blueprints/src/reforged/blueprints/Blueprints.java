package reforged.blueprints;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
@Mod("reforged_blueprints")
public class Blueprints {
    public Blueprints(IEventBus bus){bus.addListener(Blueprints::register);net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(FormationChecks::tick);}
    private static void register(RegisterPayloadHandlersEvent e){
        e.registrar("1").optional().playToClient(LargeBlueprint.TYPE,LargeBlueprint.CODEC,(msg,context)->msg.packet().handle(context));
    }
}

