package lumenraku.imclassicrender.client;

/**
 * Live state of the classic glow particles: the pool, the 10 ms spawn gate and the level they belong to.
 * Render/client thread only.
 */
public final class GlowParticles {
    private final GlowParticlePool pool = new GlowParticlePool(GlowParticlePool.DEFAULT_MAX);
    private long lastSpawn;
    private Object lastLevel;

    /** True at most once per {@link ParticleGate#THROTTLE_MS}; a true result starts the next interval. */
    public boolean spawnFrameDue(long nowMs) {
        if (nowMs <= lastSpawn + ParticleGate.THROTTLE_MS) {
            return false;
        }
        lastSpawn = nowMs;
        return true;
    }

    public void add(GlowParticle p) {
        pool.add(p);
    }

    /**
     * Client tick end. A different level (compared by identity) drops every particle first; no level or a paused
     * game does not advance them.
     */
    public void tick(Object level, boolean paused) {
        if (level != lastLevel) {
            pool.clear();
            lastLevel = level;
        }
        if (level == null || paused) {
            return;
        }
        pool.tickAll();
    }

    /** Logging out: drop everything and forget the level. */
    public void clear() {
        pool.clear();
        lastLevel = null;
    }

    public boolean isEmpty() {
        return pool.isEmpty();
    }

    public GlowParticlePool pool() {
        return pool;
    }
}
