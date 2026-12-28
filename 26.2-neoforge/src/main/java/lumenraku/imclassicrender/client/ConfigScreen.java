package lumenraku.imclassicrender.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * In-game settings for the shader glow, laid out by {@link ConfigLayout}. The strength slider can only be moved in
 * MANUAL and otherwise shows the preset's strength. Every
 * change is written to the config value at once, and the renderer reads it every frame, so the world behind this
 * screen updates live. The file is saved when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private final Screen parent;
    private StrengthSlider strength;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("imclassicrender.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        int w = ConfigLayout.WIDTH, h = ConfigLayout.HEIGHT;

        addRenderableWidget(CycleButton.<ShaderGlow.Mode>builder(
                        mode -> Component.translatable("imclassicrender.config.shaderGlow." + mode.name().toLowerCase(java.util.Locale.ROOT)),
                        ClientConfig.SHADER_GLOW.get())
                .withValues(ShaderGlow.Mode.values())
                .create(r.x(), r.shaderGlow(), w, h, Component.translatable("imclassicrender.config.shaderGlow"),
                        (button, value) -> {
                            ClientConfig.SHADER_GLOW.set(value);
                            strength.refresh();
                        }));
        strength = addRenderableWidget(new StrengthSlider(r.x(), r.strength()));
        addRenderableWidget(CycleButton.onOffBuilder(ClientConfig.FALLBACK_GLOW.get())
                .withTooltip(value -> Tooltip.create(Component.translatable("imclassicrender.config.fallbackGlow.tooltip")))
                .create(r.x(), r.fallback(), w, h, Component.translatable("imclassicrender.config.fallbackGlow"),
                        (button, value) -> ClientConfig.FALLBACK_GLOW.set(value)));

        addRenderableWidget(Button.builder(Component.translatable("imclassicrender.config.reset"), button -> resetDefaults())
                .bounds(r.x(), r.buttons(), r.buttonWidth(), h).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(r.doneX(), r.buttons(), r.buttonWidth(), h).build());
    }

    /** In a world, skip the background (and the 1.20.5+ blur) so the particles stay visible as a live preview. */
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft == null || minecraft.level == null) {
            super.extractBackground(graphics, mouseX, mouseY, partialTick);
        } else {
            minecraft.gui.hud.extractDeferredSubtitles();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        graphics.centeredText(font, title, width / 2, r.title(), 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("imclassicrender.config.note"),
                width / 2, r.note(), 0xFFA0A0A0);
    }

    /** Puts every option back to its config default and rebuilds the widgets so they show the new values. */
    private void resetDefaults() {
        ClientConfig.SHADER_GLOW.set(ClientConfig.SHADER_GLOW.getDefault());
        ClientConfig.GLOW_STRENGTH.set(ClientConfig.GLOW_STRENGTH.getDefault());
        ClientConfig.FALLBACK_GLOW.set(ClientConfig.FALLBACK_GLOW.getDefault());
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
            minecraft.gui.setScreen(parent);
        }
    }

    /** Shows the strength in use; it only moves, and only saves, in MANUAL. */
    private static final class StrengthSlider extends AbstractSliderButton {
        StrengthSlider(int x, int y) {
            super(x, y, ConfigLayout.WIDTH, ConfigLayout.HEIGHT, Component.empty(), 0.0);
            refresh();
        }

        void refresh() {
            value = SliderMath.toFraction(ClientConfig.strength(), ConfigSchema.GLOW_STRENGTH_MIN,
                    ConfigSchema.GLOW_STRENGTH_MAX);
            active = ClientConfig.SHADER_GLOW.get().adjustable();
            updateMessage();
        }

        private double current() {
            return SliderMath.toValue(value, ConfigSchema.GLOW_STRENGTH_MIN, ConfigSchema.GLOW_STRENGTH_MAX,
                    ConfigSchema.GLOW_STRENGTH_STEP);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("imclassicrender.config.strength", Math.round(current() * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            if (active) {
                ClientConfig.GLOW_STRENGTH.set(current());
            }
        }
    }
}
