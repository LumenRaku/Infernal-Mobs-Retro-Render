package lumenraku.imclassicrender.client;

import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.function.Consumer;

/** Bounded set of live glow particles; the oldest is dropped when full. Not thread-safe (render thread only). */
public final class GlowParticlePool {
    public static final int DEFAULT_MAX = 2048;

    private final int max;
    private final ArrayDeque<GlowParticle> particles = new ArrayDeque<>();

    public GlowParticlePool(int max) {
        this.max = max;
    }

    public void add(GlowParticle p) {
        while (particles.size() >= max) {
            particles.pollFirst();
        }
        particles.addLast(p);
    }

    public void tickAll() {
        Iterator<GlowParticle> it = particles.iterator();
        while (it.hasNext()) {
            GlowParticle p = it.next();
            p.tick();
            if (p.isRemoved()) {
                it.remove();
            }
        }
    }

    public void forEach(Consumer<GlowParticle> action) {
        particles.forEach(action);
    }

    public int size() {
        return particles.size();
    }

    public boolean isEmpty() {
        return particles.isEmpty();
    }

    public void clear() {
        particles.clear();
    }
}
