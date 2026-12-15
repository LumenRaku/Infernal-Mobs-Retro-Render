package lumenraku.imclassicrender.client;

import java.util.ArrayList;
import java.util.List;

/**
 * What the 1.12.2 Infernal Mobs health bar draws and where: pink bar, sky-blue name over it, white modifier lines
 * below. Horizontal centring of each line needs the font, so the version code does that.
 */
public final class BossBarModel {
    public static final int NAME_COLOR = 0x2F96EB;
    public static final int MODIFIER_COLOR = 0xFFFFFF;

    /** One text line: drawn centred, with shadow. */
    public record Line(String text, int y, int color) {}

    /**
     * @param x     left edge of the bar
     * @param baseY top of the bar
     * @param fill  width of the filled part, 0..{@link BossBarLayout#WIDTH}
     */
    public record Frame(int x, int baseY, int fill, List<Line> lines) {}

    private BossBarModel() {}

    /**
     * @param vanillaBars number of vanilla boss bars on screen (ours goes below them)
     * @param modifiers   modifier display lines; drawing stops at the first null
     * @return the frame to draw, or null when the bar would be past the top third of the screen
     */
    public static Frame layout(int screenWidth, int screenHeight, int vanillaBars, float health, float maxHealth,
                               String name, String[] modifiers) {
        int baseY = BossBarLayout.baseY(vanillaBars);
        if (!BossBarLayout.isVisible(baseY, screenHeight)) {
            return null;
        }
        List<Line> lines = new ArrayList<>();
        int y = BossBarLayout.nameY(baseY);
        if (name != null) {
            lines.add(new Line(name, y, NAME_COLOR));
        }
        if (modifiers != null) {
            for (int i = 0; i < modifiers.length && modifiers[i] != null; i++) {
                y += BossBarLayout.LINE_SPACING;
                lines.add(new Line(modifiers[i], y, MODIFIER_COLOR));
            }
        }
        return new Frame(BossBarLayout.x(screenWidth), baseY, BossBarLayout.fillWidth(health, maxHealth), lines);
    }
}
