package dk.reforged;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod("reforged_additions")
public class Integration {
    public Integration(IEventBus bus) { bus.addListener(this::registerNetwork); }

    private void registerNetwork(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(SwitchSight.TYPE, SwitchSight.CODEC, SwitchSight::handle);
    }
}
