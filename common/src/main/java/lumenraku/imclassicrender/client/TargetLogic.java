package lumenraku.imclassicrender.client;

/**
 * Which infernal mob the health bar shows, and when to ask the server about it. Takes over the requests Infernal
 * Mobs' own (cancelled) boss bar used to send. Pure: the entity type and the clock come from the caller.
 */
public final class TargetLogic<T> {
    public static final long RETAIN_MS = 3000L;
    public static final long PACKET_INTERVAL_MS = 250L;

    /** The version-specific side: entity checks and server requests. */
    public interface World<T> {
        /** Its Infernal Mobs modifiers are known client-side. */
        boolean isInfernal(T e);

        /** Could be infernal (a mob or monster), so worth asking the server about. */
        boolean isQueryable(T e);

        /** Still alive and in the world. */
        boolean isValid(T e);

        void requestMods(T e);

        void requestHealth(T e);
    }

    private final World<T> world;
    private final RetainTimer<T> retain = new RetainTimer<>(RETAIN_MS);
    /** Separate gates so modifier queries never starve the health refresh of the shown target. */
    private final RetainTimer.Throttle modsGate = new RetainTimer.Throttle(PACKET_INTERVAL_MS);
    private final RetainTimer.Throttle healthGate = new RetainTimer.Throttle(PACKET_INTERVAL_MS);

    public TargetLogic(World<T> world) {
        this.world = world;
    }

    /**
     * @param aimed the entity under the crosshair, or null
     * @return the target to draw, or null
     */
    public T update(T aimed, long nowMs) {
        if (aimed != null && !world.isInfernal(aimed)) {
            // Like 1.12.2: aiming at a non-infernal entity hides the bar (a retained target returns afterwards).
            if (world.isQueryable(aimed) && modsGate.tryAcquire(nowMs)) {
                world.requestMods(aimed);
            }
            return null;
        }
        T shown = retain.resolve(aimed, nowMs, e -> world.isValid(e) && world.isInfernal(e));
        if (shown != null && healthGate.tryAcquire(nowMs)) {
            world.requestHealth(shown);
        }
        return shown;
    }
}
