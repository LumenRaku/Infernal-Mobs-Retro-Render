package lumenraku.imclassicrender.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * In-game settings for the shader glow and the fallback particle glow, laid out by {@link ConfigLayout}. Every
 * change is written to the config value at once, and the renderer reads it every frame, so the world behind this
 * screen updates live. The file is saved when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("imclassicrender.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        int w = ConfigLayout.WIDTH, h = ConfigLayout.HEIGHT;

        addRenderableWidget(CycleButton.<ShaderGlow.Mode>builder(
                        mode -> Component.translatable("imclassicrender.config.shaderGlow." + mode.name().toLowerCase(java.util.Locale.ROOT)))
                .withValues(ShaderGlow.Mode.values())
                .withInitialValue(ClientConfig.SHADER_GLOW.get())
                .create(r.x(), r.shaderGlow(), w, h, Component.translatable("imclassicrender.config.shaderGlow"),
                        (button, value) -> ClientConfig.SHADER_GLOW.set(value)));
        addRenderableWidget(CycleButton.onOffBuilder(ClientConfig.GLOW_ENABLED.get())
                .create(r.x(), r.glowToggle(), w, h, Component.translatable("imclassicrender.config.glow"),
                        (button, value) -> ClientConfig.GLOW_ENABLED.set(value)));
        addRenderableWidget(new ValueSlider(r.x(), r.glowAlpha(), ClientConfig.GLOW_ALPHA, ConfigSchema.GLOW_ALPHA_MIN,
                ConfigSchema.GLOW_ALPHA_MAX, ConfigSchema.GLOW_ALPHA_STEP, "imclassicrender.config.glowAlpha", "%.2f"));

        addRenderableWidget(Button.builder(Component.translatable("imclassicrender.config.reset"), button -> resetDefaults())
                .bounds(r.x(), r.buttons(), r.buttonWidth(), h).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(r.doneX(), r.buttons(), r.buttonWidth(), h).build());
    }

    /** In a world, skip the background (and the 1.20.5+ blur) so the particles stay visible as a live preview. */
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft == null || minecraft.level == null) {
            super.renderBackground(graphics, mouseX, mouseY, partialTick);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        graphics.drawCenteredString(font, title, width / 2, r.title(), 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("imclassicrender.config.note"),
                width / 2, r.note(), 0xA0A0A0);
    }

    /** Puts every option back to its config default and rebuilds the widgets so they show the new values. */
    private void resetDefaults() {
        ClientConfig.SHADER_GLOW.set(ClientConfig.SHADER_GLOW.getDefault());
        ClientConfig.GLOW_ENABLED.set(ClientConfig.GLOW_ENABLED.getDefault());
        ClientConfig.GLOW_ALPHA.set(ClientConfig.GLOW_ALPHA.getDefault());
        rebuildWidgets();
    }

    /** Keep the game running behind the screen so particles keep moving while adjusting. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        ClientConfig.SPEC.save();
        if (minecraft != null) {
            minecraft.setScreen(parent);
        }
    }

    /** Slider bound to a double config value with a fixed range and step. */
    private static final class ValueSlider extends AbstractSliderButton {
        private final ModConfigSpec.DoubleValue config;
        private final double min, max, step;
        private final String key, format;

        ValueSlider(int x, int y, ModConfigSpec.DoubleValue config, double min, double max, double step,
                    String key, String format) {
            super(x, y, ConfigLayout.WIDTH, ConfigLayout.HEIGHT, Component.empty(),
                    SliderMath.toFraction(config.get(), min, max));
            this.config = config;
            this.min = min;
            this.max = max;
            this.step = step;
            this.key = key;
            this.format = format;
            updateMessage();
        }

        private double current() {
            return SliderMath.toValue(value, min, max, step);
        }

        @Override
        protected void updateMessage() {
            if (key == null) {
                return; // called from the super constructor before our fields are set
            }
            setMessage(Component.translatable(key, String.format(java.util.Locale.ROOT, format, current())));
        }

        @Override
        protected void applyValue() {
            config.set(current());
        }
    }
}
