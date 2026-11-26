package dk.reforged.arsenal.client;
import dk.reforged.arsenal.Arsenal;
import dk.reforged.arsenal.mixin.MapAccess;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import ua.zentix.incoming.client.screen.*;
@EventBusSubscriber(modid=Arsenal.ID,value=Dist.CLIENT)
public final class ScreenHooks {
    @SubscribeEvent public static void opening(ScreenEvent.Opening event){
        if(event.getNewScreen() instanceof RemoteScreen remote)event.setNewScreen(new CommandScreen(remote));
        else if(event.getNewScreen() instanceof MapScreen map)event.setNewScreen(new TargetingScreen(((MapAccess)map).arsenal$remote()));
    }
}
