package lumenraku.imclassicrender.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuadBuilderTest {
    private static final float S = 0.1125f; // quadSize with every random value 0.5
    private static final float[][] UV = {{0.1f, 0.2f, 0.3f, 0.4f}};
    private static final float SIN45 = (float) Math.sin(Math.PI / 4);

    private static List<float[]> build(double camX, double camY, double camZ, float qx, float qy, float qz, float qw) {
        GlowParticlePool pool = new GlowParticlePool(4);
        pool.add(new GlowParticle(1, 2, 3, 0, -0.5, 0, () -> 0.5));
        List<float[]> out = new ArrayList<>();
        QuadBuilder.build(pool, 0f, camX, camY, camZ, qx, qy, qz, qw, UV, 0.7f,
                (x, y, z, r, g, b, a, u, v) -> out.add(new float[] {x, y, z, r, g, b, a, u, v}));
        return out;
    }

    private static void assertVertex(float[] v, float x, float y, float z, float u, float vv) {
        assertEquals(x, v[0], 1e-5);
        assertEquals(y, v[1], 1e-5);
        assertEquals(z, v[2], 1e-5);
        assertEquals(u, v[7], 1e-7);
        assertEquals(vv, v[8], 1e-7);
    }

    @Test void identityRotationMatchesVanillaCornerOrder() {
        List<float[]> out = build(0, 0, 0, 0, 0, 0, 1);
        assertEquals(4, out.size());
        assertVertex(out.get(0), 1 - S, 2 - S, 3, 0.2f, 0.4f);
        assertVertex(out.get(1), 1 - S, 2 + S, 3, 0.2f, 0.3f);
        assertVertex(out.get(2), 1 + S, 2 + S, 3, 0.1f, 0.3f);
        assertVertex(out.get(3), 1 + S, 2 - S, 3, 0.1f, 0.4f);
        GlowParticle ref = new GlowParticle(1, 2, 3, 0, -0.5, 0, () -> 0.5);
        for (float[] v : out) {
            assertEquals(ref.r(), v[3]);
            assertEquals(ref.g(), v[4]);
            assertEquals(ref.b(), v[5]);
            assertEquals(0.7f, v[6]);
        }
    }

    @Test void yaw90RotatesCornersAroundY() {
        List<float[]> out = build(0, 0, 0, 0, SIN45, 0, SIN45);
        assertVertex(out.get(0), 1, 2 - S, 3 + S, 0.2f, 0.4f);
        assertVertex(out.get(2), 1, 2 + S, 3 - S, 0.1f, 0.3f);
    }

    /** Rotates (x, y, 0) by unit quaternion q as q·v·q* (Hamilton products in double), independent of QuadBuilder. */
    private static double[] rotate(double qx, double qy, double qz, double qw, double x, double y) {
        // t = q · (x, y, 0, 0)
        double tw = -qx * x - qy * y;
        double tx = qw * x - qz * y;
        double ty = qw * y + qz * x;
        double tz = qx * y - qy * x;
        // r = t · conj(q)
        return new double[] {
                -tw * qx + tx * qw - ty * qz + tz * qy,
                -tw * qy + ty * qw - tz * qx + tx * qz,
                -tw * qz + tz * qw - tx * qy + ty * qx};
    }

    @Test void arbitraryUnitQuaternionMatchesHamiltonProduct() {
        double n = Math.sqrt(0.2 * 0.2 + 0.3 * 0.3 + 0.4 * 0.4 + 0.843 * 0.843);
        double qx = 0.2 / n, qy = 0.3 / n, qz = 0.4 / n, qw = 0.843 / n;
        List<float[]> out = build(0, 0, 0, (float) qx, (float) qy, (float) qz, (float) qw);
        double[][] corners = {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}};
        for (int i = 0; i < 4; i++) {
            double[] r = rotate(qx, qy, qz, qw, corners[i][0], corners[i][1]);
            assertEquals(1 + r[0] * S, out.get(i)[0], 1e-5, "x of corner " + i);
            assertEquals(2 + r[1] * S, out.get(i)[1], 1e-5, "y of corner " + i);
            assertEquals(3 + r[2] * S, out.get(i)[2], 1e-5, "z of corner " + i);
        }
    }

    @Test void cameraOffsetIsSubtracted() {
        List<float[]> out = build(1, 2, 3, 0, 0, 0, 1);
        assertVertex(out.get(0), -S, -S, 0, 0.2f, 0.4f);
    }
}
