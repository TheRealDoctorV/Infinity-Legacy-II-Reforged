package reforged.scale;

import org.joml.Vector3f;
import com.tacz.guns.client.resource.pojo.TransformScale;

public final class DisplayScale extends TransformScale {
    private final Vector3f fixed;

    public DisplayScale(Vector3f ground) {
        // Wall Display bakes with an outer 0.5 scale. Keep its orientation and origin.
        fixed = ground == null ? new Vector3f(2f) : new Vector3f(ground).mul(2f);
    }

    @Override public Vector3f getFixed() { return fixed; }
}

