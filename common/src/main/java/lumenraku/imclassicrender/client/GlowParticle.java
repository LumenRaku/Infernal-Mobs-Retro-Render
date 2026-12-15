package lumenraku.imclassicrender.client;

import java.util.function.DoubleSupplier;

/**
 * Pure simulation of one vanilla 1.20.1 SpellParticle (ENTITY_EFFECT), so we can draw it ourselves
 * with an emissive render type. Constants follow vanilla Particle + SpellParticle, including their
 * float literals. Random values are injected (uniform [0, 1)), which keeps the class testable.
 */
public final class GlowParticle {
    private static final float FRICTION = 0.96F;
    private static final float GRAVITY = -0.1F;

    private double xo, yo, zo;
    private double x, y, z;
    private double xd, yd, zd;
    private int age;
    private final int lifetime;
    private final float quadSize;
    private final float r, g, b;
    private boolean removed;

    /**
     * @param a,b,c the 1.12.2 colour/velocity arguments: b feeds vertical motion like vanilla,
     *              all three become the rainbow colour
     */
    public GlowParticle(double x, double y, double z, double a, double b, double c, DoubleSupplier rand) {
        this.x = this.xo = x;
        this.y = this.yo = y;
        this.z = this.zo = z;

        // Particle(level, x, y, z, xa, ya, za) as called by SpellParticle with xa/za = 0.5 - random
        double xa = 0.5D - rand.getAsDouble();
        double za = 0.5D - rand.getAsDouble();
        xd = xa + (rand.getAsDouble() * 2.0D - 1.0D) * (double) 0.4F;
        yd = b + (rand.getAsDouble() * 2.0D - 1.0D) * (double) 0.4F;
        zd = za + (rand.getAsDouble() * 2.0D - 1.0D) * (double) 0.4F;
        double speed = (rand.getAsDouble() + rand.getAsDouble() + 1.0D) * (double) 0.15F;
        double len = Math.sqrt(xd * xd + yd * yd + zd * zd);
        if (len > 0.0D) {
            xd = xd / len * speed * (double) 0.4F;
            yd = yd / len * speed * (double) 0.4F + (double) 0.1F;
            zd = zd / len * speed * (double) 0.4F;
        } else {
            yd = 0.1F;
        }

        // SpellParticle
        yd *= 0.2F;
        if (a == 0.0D && c == 0.0D) {
            xd *= 0.1F;
            zd *= 0.1F;
        }
        quadSize = 0.1F * ((float) rand.getAsDouble() * 0.5F + 0.5F) * 2.0F * 0.75F;
        lifetime = (int) (8.0D / (rand.getAsDouble() * 0.8D + 0.2D));

        this.r = RainbowColor.of(a);
        this.g = RainbowColor.of(b);
        this.b = RainbowColor.of(c);
    }

    /** Vanilla Particle.tick with hasPhysics = false. */
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            removed = true;
            return;
        }
        yd -= 0.04D * (double) GRAVITY;
        x += xd;
        y += yd;
        z += zd;
        xd *= FRICTION;
        yd *= FRICTION;
        zd *= FRICTION;
    }

    /** SpriteSet.get(age, lifetime): frame {@code age * (frames - 1) / lifetime}. */
    public int spriteIndex(int frames) {
        return Math.min(frames - 1, Math.max(0, age * (frames - 1) / Math.max(1, lifetime)));
    }

    public double lerpX(float pt) { return xo + (x - xo) * pt; }
    public double lerpY(float pt) { return yo + (y - yo) * pt; }
    public double lerpZ(float pt) { return zo + (z - zo) * pt; }

    public boolean isRemoved() { return removed; }
    public int lifetime() { return lifetime; }
    public float quadSize() { return quadSize; }
    public double x() { return x; }
    public double y() { return y; }
    public double z() { return z; }
    public double yo() { return yo; }
    public double xd() { return xd; }
    public double yd() { return yd; }
    public double zd() { return zd; }
    public float r() { return r; }
    public float g() { return g; }
    public float b() { return b; }
}
