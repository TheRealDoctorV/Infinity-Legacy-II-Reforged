package reforged.blueprints.mixin;
import appeng.api.networking.IGrid;
import igentuman.mbtool.integration.ae2.AE2Helper;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(value=AE2Helper.class,remap=false)
public interface GridAccess {
    @Invoker("getPlayerGrid") static IGrid reforged$grid(ServerPlayer p){throw new AssertionError();}
}

