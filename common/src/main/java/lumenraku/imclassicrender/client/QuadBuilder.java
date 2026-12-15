package lumenraku.imclassicrender.client;

/**
 * Camera-facing quads for the glow particles, with the same corner order and UVs as vanilla SingleQuadParticle.
 * The camera rotation is a plain quaternion so every Minecraft version (JOML or com.mojang.math) can pass it in.
 */
public final class QuadBuilder {
    private QuadBuilder() {}

    /**
     * Writes four vertices per particle in {@code pool}.
     *
     * @param frameUv animation frames, each {@code {u0, u1, v0, v1}}
     * @param alpha   vertex alpha for this pass
     */
    public static void build(GlowParticlePool pool, float partialTick, double camX, double camY, double camZ,
                             float qx, float qy, float qz, float qw, float[][] frameUv, float alpha,
                             VertexSink sink) {
        // Rotation of the corners (cx, cy, 0): the first two matrix columns of the quaternion, as JOML's
        // Quaternionf.transform computes them (normalised by k).
        float xx = qx * qx, yy = qy * qy, zz = qz * qz, ww = qw * qw;
        float xy = qx * qy, xz = qx * qz, yz = qy * qz, xw = qx * qw, yw = qy * qw, zw = qz * qw;
        float k = 1.0F / (xx + yy + zz + ww);
        float m00 = (xx - yy - zz + ww) * k, m01 = 2.0F * (xy - zw) * k;
        float m10 = 2.0F * (xy + zw) * k, m11 = (yy - xx - zz + ww) * k;
        float m20 = 2.0F * (xz - yw) * k, m21 = 2.0F * (yz + xw) * k;

        pool.forEach(p -> {
            float px = (float) (p.lerpX(partialTick) - camX);
            float py = (float) (p.lerpY(partialTick) - camY);
            float pz = (float) (p.lerpZ(partialTick) - camZ);
            float[] uv = frameUv[p.spriteIndex(frameUv.length)];
            float u0 = uv[0], u1 = uv[1], v0 = uv[2], v1 = uv[3];
            float s = p.quadSize();
            float r = p.r(), g = p.g(), b = p.b();
            corner(sink, -1, -1, m00, m01, m10, m11, m20, m21, s, px, py, pz, r, g, b, alpha, u1, v1);
            corner(sink, -1, 1, m00, m01, m10, m11, m20, m21, s, px, py, pz, r, g, b, alpha, u1, v0);
            corner(sink, 1, 1, m00, m01, m10, m11, m20, m21, s, px, py, pz, r, g, b, alpha, u0, v0);
            corner(sink, 1, -1, m00, m01, m10, m11, m20, m21, s, px, py, pz, r, g, b, alpha, u0, v1);
        });
    }

    private static void corner(VertexSink sink, float cx, float cy, float m00, float m01, float m10, float m11,
                               float m20, float m21, float size, float px, float py, float pz,
                               float r, float g, float b, float a, float u, float v) {
        sink.vertex((m00 * cx + m01 * cy) * size + px, (m10 * cx + m11 * cy) * size + py,
                (m20 * cx + m21 * cy) * size + pz, r, g, b, a, u, v);
    }
}
