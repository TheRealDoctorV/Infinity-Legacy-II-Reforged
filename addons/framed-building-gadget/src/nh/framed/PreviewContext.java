package nh.framed;

import com.direwolf20.buildinggadgets2.util.FakeRenderingWorld;
import xfacthd.framedblocks.api.blueprint.BlueprintData;

// Only accessed on the client render thread while the gadget's vertex buffers are being rebuilt.
public final class PreviewContext {
    public static BlueprintData sample;
    public static FakeRenderingWorld world;
    private PreviewContext() {}
}
