package reforged.display.mixin;

import dev.kiyo.wallgun.client.GunMeshes;
import org.spongepowered.asm.mixin.*;
import reforged.display.MeshBounds;

@Mixin(value=GunMeshes.Mesh.class,remap=false)
abstract class MeshBoundsMixin implements MeshBounds {
    @Unique private float reforged$bottom = Float.NaN;

    public float reforged$minY() {
        if (Float.isNaN(reforged$bottom)) {
            GunMeshes.Mesh mesh = (GunMeshes.Mesh)(Object)this;
            float bottom = Float.POSITIVE_INFINITY;
            for (var vertices : mesh.materials().values())
                for (var vertex : vertices) bottom = Math.min(bottom, vertex.y());
            reforged$bottom = Float.isFinite(bottom) ? bottom : 0;
        }
        return reforged$bottom;
    }
}
