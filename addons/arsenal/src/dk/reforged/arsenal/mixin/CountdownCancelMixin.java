package dk.reforged.arsenal.mixin;
import java.util.UUID;
import dk.reforged.arsenal.TestFlightServer;
import net.minecraft.server.MinecraftServer;
import ua.zentix.incoming.strike.ServerActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Native cancel/clear paths must also cancel not-yet-launched custom orders. */
@Mixin(value=ServerActions.class,remap=false)
public abstract class CountdownCancelMixin {
    @Inject(method="recall(Lnet/minecraft/server/MinecraftServer;Ljava/util/UUID;Ljava/lang/String;)Lua/zentix/incoming/strike/ServerActions$Recalled;",at=@At("HEAD"))
    private static void recall(MinecraftServer server,UUID owner,String who,CallbackInfoReturnable<?> ci){TestFlightServer.cancel(owner);}
    @Inject(method="clearAll",at=@At("HEAD"))
    private static void clearAll(MinecraftServer server,boolean nuclear,String who,CallbackInfoReturnable<Integer> ci){TestFlightServer.cancelAll();}
}
