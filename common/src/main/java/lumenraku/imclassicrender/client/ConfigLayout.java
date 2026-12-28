package lumenraku.imclassicrender.client;

/** Positions on the in-game settings screen, centred vertically. Pure, so every version lays it out the same. */
public final class ConfigLayout {
    public static final int WIDTH = 200;
    public static final int HEIGHT = 20;
    public static final int GAP = 22;
    /** Title + note + 4 widget rows + 2 group gaps, used to centre the screen vertically. */
    public static final int TOTAL_HEIGHT = 28 + GAP * 4 + 8 * 2;

    /**
     * @param x           left edge of every widget (and of the reset button)
     * @param title       title text y; the note is drawn at {@code note}
     * @param strength    glow strength slider y
     * @param fallback    fallback glow toggle y
     * @param buttonWidth width of the reset and done buttons
     * @param doneX       left edge of the done button
     */
    public record Rows(int x, int title, int note, int shaderGlow, int strength, int fallback, int buttons,
                       int buttonWidth, int doneX) {}

    private ConfigLayout() {}

    public static Rows of(int screenWidth, int screenHeight) {
        int top = Math.max(8, (screenHeight - TOTAL_HEIGHT) / 2);
        int x = screenWidth / 2 - WIDTH / 2;
        int shaderGlow = top + 28;
        int strength = shaderGlow + GAP;
        int fallback = strength + GAP + 8;
        int buttonWidth = (WIDTH - 4) / 2;
        return new Rows(x, top, top + 12, shaderGlow, strength, fallback, fallback + GAP + 8,
                buttonWidth, x + WIDTH - buttonWidth);
    }
}
