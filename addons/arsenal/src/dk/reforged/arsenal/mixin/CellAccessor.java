package dk.reforged.arsenal.mixin;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(targets="ua.zentix.incoming.client.screen.RemoteScreen$Cell",remap=false)
public interface CellAccessor {
    @Accessor("button") AbstractWidget reforged$button();
}
