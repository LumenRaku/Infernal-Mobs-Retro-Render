package lumenraku.imclassicrender.client;

import java.util.function.DoubleSupplier;

/**
 * 1.12.2 RendererBossGlow spawn maths for one infernal mob: position inside its bounding box, the out-of-range
 * "velocity" arguments that double as colour, then vanilla's 32-block and particle-setting filters. The order of
 * random calls is part of the look, so every version uses this one implementation.
 */
public final class GlowSpawner {
    private GlowSpawner() {}

    /**
     * @param particleStatus {@code ParticleStatus#getId()}: 0 all, 1 decreased, 2 minimal
     * @return the new particle, or null when it is out of range or dropped by the particle setting
     */
    public static GlowParticle spawn(double ex, double ey, double ez, float width, float height,
                                     double camX, double camY, double camZ, int particleStatus, DoubleSupplier rand) {
        // Same call order as 1.12.2: x, y, z, then the three colour/velocity arguments.
        double x = ex + (rand.getAsDouble() - 0.5D) * width;
        double y = ey + rand.getAsDouble() * height - 0.25D;
        double z = ez + (rand.getAsDouble() - 0.5D) * width;
        double a = (rand.getAsDouble() - 0.5D) * 2.0D;
        double b = -rand.getAsDouble();
        double c = (rand.getAsDouble() - 0.5D) * 2.0D;

        double dx = x - camX, dy = y - camY, dz = z - camZ;
        // Out of range: dropped before the setting roll, so no random value is consumed for it.
        if (dx * dx + dy * dy + dz * dz > ParticleGate.MAX_DIST_SQ) {
            return null;
        }
        if (!ParticleGate.allow(particleStatus, rand.getAsDouble())) {
            return null;
        }
        return new GlowParticle(x, y, z, a, b, c, rand);
    }
}
