package dk.reforged.arsenal.mixin;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(targets="ua.zentix.incoming.client.screen.RemoteScreen$Choice",remap=false)
public interface ChoiceAccess {
    @Accessor("label") Component arsenal$label();
    @Accessor("player") String arsenal$player();
    @Accessor("aircraft") UUID arsenal$aircraft();
}
