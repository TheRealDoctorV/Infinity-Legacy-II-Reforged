package reforged.builder.mixin;

import igentuman.mbtool.client.render.*;
import igentuman.mbtool.util.MultiblockStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import reforged.builder.PreviewPorts;

@Mixin(value = MultiblockRenderer.class, remap = false)
abstract class MenuPreviewMixin {
    @Redirect(method = "getOrBakeMesh", at = @At(value = "INVOKE", target = "Ligentuman/mbtool/client/render/StructureMesh;rebuild(Ligentuman/mbtool/client/render/FakeStructureLevel;)V"))
    private static void menuParts(StructureMesh mesh, FakeStructureLevel view, MultiblockStructure shape) {
        ((PreviewPorts)mesh).setOutlet(PreviewPorts.outlet(shape, 0));
        mesh.rebuild(view);
    }
}
