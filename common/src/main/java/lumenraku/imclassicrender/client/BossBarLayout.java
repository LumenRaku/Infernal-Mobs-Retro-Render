package lumenraku.imclassicrender.client;

/** Pure layout maths for the 1.12.2-style Infernal Mobs health bar. */
public final class BossBarLayout {
    public static final int WIDTH = 182;
    public static final int HEIGHT = 5;
    /** Height one vanilla boss bar (bar + name line) occupies. */
    public static final int ROW_HEIGHT = 19;
    public static final int TOP = 12;
    public static final int LINE_SPACING = 10;

    private BossBarLayout() {}

    public static int baseY(int vanillaBarCount) {
        return TOP + ROW_HEIGHT * vanillaBarCount;
    }

    public static int x(int screenWidth) {
        return screenWidth / 2 - WIDTH / 2;
    }

    /** 1.12.2 used (int)(hp / max * 183), which could overrun the texture by one pixel; clamp it. */
    public static int fillWidth(float hp, float max) {
        if (!(max > 0f)) {
            return 0;
        }
        float ratio = hp / max;
        if (Float.isNaN(ratio)) {
            return 0;
        }
        return Math.max(0, Math.min(WIDTH, (int) (ratio * (WIDTH + 1))));
    }

    /** Vanilla stops drawing boss bars once they pass the top third of the screen. */
    public static boolean isVisible(int baseY, int screenHeight) {
        return baseY < screenHeight / 3;
    }

    public static int nameY(int baseY) {
        return baseY - 2;
    }
}
