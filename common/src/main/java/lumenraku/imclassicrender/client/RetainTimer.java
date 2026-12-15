package lumenraku.imclassicrender.client;

import java.util.function.Predicate;

/**
 * Keeps showing the last aimed-at target for a while after the crosshair leaves it,
 * like 1.12.2's healthBarRetainTime. Pure: time is passed in.
 */
public final class RetainTimer<T> {
    private final long retainMs;
    private T retained;
    private long until;

    public RetainTimer(long retainMs) {
        this.retainMs = retainMs;
    }

    /**
     * @param current    the target under the crosshair right now, or null
     * @param stillValid whether a retained target may still be shown (alive, loaded, ...)
     * @return the target to display, or null
     */
    public T resolve(T current, long nowMs, Predicate<T> stillValid) {
        if (current != null) {
            retained = current;
            until = nowMs + retainMs;
            return current;
        }
        if (retained != null && nowMs < until && stillValid.test(retained)) {
            return retained;
        }
        retained = null;
        return null;
    }

    /** Minimum-interval gate for server requests. */
    public static final class Throttle {
        private final long intervalMs;
        private long next;

        public Throttle(long intervalMs) {
            this.intervalMs = intervalMs;
        }

        public boolean tryAcquire(long nowMs) {
            if (nowMs < next) {
                return false;
            }
            next = nowMs + intervalMs;
            return true;
        }
    }
}
