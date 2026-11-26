package dk.reforged.arsenal.mixin;

import dk.reforged.arsenal.StructuralRays;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Retains Incoming's chunk holds, time budget, event hooks and block application. */
@Mixin(targets="ua.zentix.incoming.warhead.StagedExplosion",remap=false)
public abstract class StructuralRaysMixin implements StructuralRays {
    @Shadow @Final private static double[] RAY_X;
    @Shadow @Final private static double[] RAY_Y;
    @Shadow @Final private static double[] RAY_Z;
    @Unique private double[][] reforged$directions;

    @Override public void reforged$denseRays(float power){reforged$directions=StructuralRays.Directions.forPower(power);}
    @Override public int reforged$rayCount(){return reforged$directions==null?RAY_X.length:reforged$directions[0].length;}

    @Redirect(method={"start(Lnet/minecraft/server/level/ServerLevel;)Z","rays(Lnet/minecraft/server/level/ServerLevel;)Z"},at=@At(value="INVOKE",target="Lua/zentix/incoming/warhead/StagedExplosion;rays()I"))
    private int reforged$count(){return reforged$rayCount();}
    @Redirect(method="rays(Lnet/minecraft/server/level/ServerLevel;)Z",at=@At(value="FIELD",target="Lua/zentix/incoming/warhead/StagedExplosion;RAY_X:[D"))
    private double[] reforged$x(){return reforged$directions==null?RAY_X:reforged$directions[0];}
    @Redirect(method="rays(Lnet/minecraft/server/level/ServerLevel;)Z",at=@At(value="FIELD",target="Lua/zentix/incoming/warhead/StagedExplosion;RAY_Y:[D"))
    private double[] reforged$y(){return reforged$directions==null?RAY_Y:reforged$directions[1];}
    @Redirect(method="rays(Lnet/minecraft/server/level/ServerLevel;)Z",at=@At(value="FIELD",target="Lua/zentix/incoming/warhead/StagedExplosion;RAY_Z:[D"))
    private double[] reforged$z(){return reforged$directions==null?RAY_Z:reforged$directions[2];}
}
