package dk.reforged.taczfix;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class StableEulerAngles {
    private StableEulerAngles() {}

    public static boolean needsClamp(Matrix4f matrix) {
        float sine = matrix.m02();
        // Only correct finite rounding overshoot around a unit rotation matrix.
        return Float.isFinite(sine) && Math.abs(sine) > 1.0f && Math.abs(sine) <= 1.00001f;
    }

    public static Vector3f extract(Matrix4f matrix) {
        if (!needsClamp(matrix)) {
            return matrix.getEulerAnglesZYX(new Vector3f());
        }
        // JOML 1.10.5 computes sqrt(1 - m02*m02). A few float ULPs beyond
        // +/-1 during TaCZ's refit interpolation otherwise poison the entire pose.
        // Copy to preserve the caller's matrix and retain JOML's exact axis order.
        return new Matrix4f(matrix)
            .m02(Math.copySign(1.0f, matrix.m02()))
            .getEulerAnglesZYX(new Vector3f());
    }
}
