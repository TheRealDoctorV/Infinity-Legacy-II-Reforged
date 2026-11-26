package reforged.hand;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Separating-axis test between the bent skin sections and the magazine envelope. */
final class SleeveClearance {
    private static final int[] RINGS = {0, 6, 12};
    private static final Vector3f[] WORLD_AXES = {
            new Vector3f(1, 0, 0), new Vector3f(0, 1, 0), new Vector3f(0, 0, 1)
    };

    static boolean fits(Matrix4f arm, float centerX, boolean slim, float[] boxes, Vector3f bend, Vector3f hand) {
        // Include the outer skin layer. Coordinates below are in magazine model pixels.
        float halfWidth = slim ? 1.8f : 2.3f;
        var x = arm.transformDirection(new Vector3f(halfWidth, 0, 0));
        var z = arm.transformDirection(new Vector3f(0, 0, 2.3f));
        var near = new Vector3f();
        var far = new Vector3f();
        arm.transformPosition(centerX, 0, 0, near).mul(16);
        for (int i = 1; i < RINGS.length; i++) {
            int t = RINGS[i];
            arm.transformPosition(centerX, t / 16f, 0, far).mul(16).fma(HandCurve.elbowWeight(t), bend).fma(HandCurve.handWeight(t), hand);
            var y = far.sub(near, new Vector3f()).mul(.5f);
            var center = near.add(y, new Vector3f());
            for (int n = 0; n < boxes.length; n += 6) {
                var extents = new Vector3f(boxes[n+3] - boxes[n], boxes[n+4] - boxes[n+1],
                        boxes[n+5] - boxes[n+2]).mul(.5f);
                var delta = new Vector3f(boxes[n], boxes[n+1], boxes[n+2]).add(extents).sub(center);
                extents.add(.12f, .12f, .12f);
                if (intersects(delta, extents, x, y, z)) return false;
            }
            near.set(far);
        }
        return true;
    }

    private static boolean intersects(Vector3f delta, Vector3f box, Vector3f x, Vector3f y, Vector3f z) {
        var normal = new Vector3f();
        for (var axis : WORLD_AXES) {
            if (separated(axis, delta, box, x, y, z)
                    || separated(x.cross(axis, normal), delta, box, x, y, z)
                    || separated(y.cross(axis, normal), delta, box, x, y, z)
                    || separated(z.cross(axis, normal), delta, box, x, y, z)) return false;
        }
        return !(separated(x.cross(y, normal), delta, box, x, y, z)
                || separated(y.cross(z, normal), delta, box, x, y, z)
                || separated(z.cross(x, normal), delta, box, x, y, z));
    }

    private static boolean separated(Vector3f axis, Vector3f delta, Vector3f box,
                                     Vector3f x, Vector3f y, Vector3f z) {
        float extent = Math.abs(axis.x) * box.x + Math.abs(axis.y) * box.y + Math.abs(axis.z) * box.z
                + Math.abs(axis.dot(x)) + Math.abs(axis.dot(y)) + Math.abs(axis.dot(z));
        return Math.abs(axis.dot(delta)) > extent + 1e-6f;
    }
}
