package reforged.builder.mixin;

import igentuman.mbtool.client.render.PreviewRenderer;
import igentuman.mbtool.client.render.StructureMesh;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PreviewRenderer.class, remap = false)
abstract class WorldPreviewMixin {
    @org.spongepowered.asm.mixin.Shadow private static igentuman.mbtool.util.MultiblockStructure structure;
    @org.spongepowered.asm.mixin.Shadow private static int rotation;

    @Redirect(method = "rebuildMesh", at = @At(value = "INVOKE", target = "Ligentuman/mbtool/client/render/StructureMesh;rebuild(Ligentuman/mbtool/client/render/FakeStructureLevel;)V"))
    private static void worldParts(StructureMesh mesh, igentuman.mbtool.client.render.FakeStructureLevel view) {
        ((reforged.builder.PreviewPorts)mesh).setOutlet(reforged.builder.PreviewPorts.outlet(structure, rotation));
        mesh.rebuild(view);
    }

    @Redirect(method = "renderPreview", at = @At(value = "INVOKE", target = "Ligentuman/mbtool/client/render/StructureMesh;draw(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;F)V"))
    private static void drawVisibleFaces(StructureMesh mesh, Matrix4f view, Matrix4f projection, float alpha) {
        mesh.draw(view, projection, alpha, true);
    }
}
