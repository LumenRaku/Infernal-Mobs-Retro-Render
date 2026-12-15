package lumenraku.imclassicrender.client;

/** Pure spawn gating that mirrors vanilla's non-forced particle rules. */
public final class ParticleGate {
    /** 1.12.2 spawned at most once per 10 ms. */
    public static final long THROTTLE_MS = 10L;
    /** Vanilla drops non-forced particles further than 32 blocks from the camera. */
    public static final double MAX_DIST_SQ = 1024.0;

    private ParticleGate() {}

    /**
     * @param particleStatusId {@code ParticleStatus#getId()}: 0 = all, 1 = decreased (2/3 kept), 2 = minimal
     * @param randomUnit       a uniform random value in [0, 1)
     */
    public static boolean allow(int particleStatusId, double randomUnit) {
        return switch (particleStatusId) {
            case 0 -> true;
            case 1 -> randomUnit >= 1.0 / 3.0; // vanilla: nextInt(3) == 0 demotes to MINIMAL, so 2/3 survive
            default -> false;
        };
    }
}
