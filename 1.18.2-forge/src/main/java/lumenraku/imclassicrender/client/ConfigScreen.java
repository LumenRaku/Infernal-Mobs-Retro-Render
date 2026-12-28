package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * In-game settings for the shader glow, laid out by {@link ConfigLayout}. The strength slider can only be moved in
 * MANUAL and otherwise shows the preset's strength. Every
 * change is written to the config value at once, and the renderer reads it every frame, so the world behind this
 * screen updates live. The file is saved when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private final Screen parent;
    private StrengthSlider strength;
    private CycleButton<Boolean> fallback;

    public ConfigScreen(Screen parent) {
        super(new TranslatableComponent("imclassicrender.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        int w = ConfigLayout.WIDTH, h = ConfigLayout.HEIGHT;

        addRenderableWidget(CycleButton.<ShaderGlow.Mode>builder(
                        mode -> new TranslatableComponent("imclassicrender.config.shaderGlow." + mode.name().toLowerCase(java.util.Locale.ROOT)))
                .withValues(ShaderGlow.Mode.values())
                .withInitialValue(ClientConfig.SHADER_GLOW.get())
                .create(r.x(), r.shaderGlow(), w, h, new TranslatableComponent("imclassicrender.config.shaderGlow"),
                        (button, value) -> {
                            ClientConfig.SHADER_GLOW.set(value);
                            strength.refresh();
                        }));
        strength = addRenderableWidget(new StrengthSlider(r.x(), r.strength()));
        fallback = addRenderableWidget(CycleButton.onOffBuilder(ClientConfig.FALLBACK_GLOW.get())
                .create(r.x(), r.fallback(), w, h, new TranslatableComponent("imclassicrender.config.fallbackGlow"),
                        (button, value) -> ClientConfig.FALLBACK_GLOW.set(value)));

        addRenderableWidget(new Button(r.x(), r.buttons(), r.buttonWidth(), h,
                new TranslatableComponent("imclassicrender.config.reset"), button -> resetDefaults()));
        addRenderableWidget(new Button(r.doneX(), r.buttons(), r.buttonWidth(), h, CommonComponents.GUI_DONE,
                button -> onClose()));
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        // In a world, skip the dark background so the particles stay visible as a live preview.
        if (minecraft == null || minecraft.level == null) {
            renderBackground(poseStack);
        }
        ConfigLayout.Rows r = ConfigLayout.of(width, height);
        drawCenteredString(poseStack, font, title, width / 2, r.title(), 0xFFFFFF);
        drawCenteredString(poseStack, font, new TranslatableComponent("imclassicrender.config.note"),
                width / 2, r.note(), 0xA0A0A0);
        super.render(poseStack, mouseX, mouseY, partialTick);
        if (fallback.isMouseOver(mouseX, mouseY)) {
            renderTooltip(poseStack, font.split(new TranslatableComponent("imclassicrender.config.fallbackGlow.tooltip"), 200), mouseX, mouseY);
        }
    }

    /** Puts every option back to its config default and rebuilds the widgets so they show the new values. */
    private void resetDefaults() {
        // 1.18.2 config values have no getDefault(); the spec is built from these same ConfigSchema defaults.
        ClientConfig.SHADER_GLOW.set(ConfigSchema.DEFAULT_SHADER_GLOW);
        ClientConfig.GLOW_STRENGTH.set(ConfigSchema.DEFAULT_GLOW_STRENGTH);
        ClientConfig.FALLBACK_GLOW.set(ConfigSchema.DEFAULT_FALLBACK_GLOW);
        clearWidgets();
        init();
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

    /** Shows the strength in use; it only moves, and only saves, in MANUAL. */
    private static final class StrengthSlider extends AbstractSliderButton {
        StrengthSlider(int x, int y) {
            super(x, y, ConfigLayout.WIDTH, ConfigLayout.HEIGHT, TextComponent.EMPTY, 0.0);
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
            setMessage(new TranslatableComponent("imclassicrender.config.strength", Math.round(current() * 100) + "%"));
        }

        @Override
        protected void applyValue() {
            if (active) {
                ClientConfig.GLOW_STRENGTH.set(current());
            }
        }
    }
}
