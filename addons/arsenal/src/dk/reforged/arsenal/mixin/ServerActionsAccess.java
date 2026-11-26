package dk.reforged.arsenal.mixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import ua.zentix.incoming.net.C2S;
import ua.zentix.incoming.strike.ServerActions;
@Mixin(value=ServerActions.class,remap=false)
public interface ServerActionsAccess {
    @Invoker("fireAim") static ServerActions.Aim arsenal$aim(ServerPlayer player,C2S.Fire order){throw new AssertionError();}
    @Invoker("fire") static void arsenal$fire(ServerPlayer player,C2S.Fire order,ServerActions.Aim aim){throw new AssertionError();}
}
