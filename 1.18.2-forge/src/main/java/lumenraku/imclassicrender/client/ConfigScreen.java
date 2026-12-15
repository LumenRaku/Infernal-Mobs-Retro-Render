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
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * In-game settings for the shader glow and the fallback particle glow, laid out by {@link ConfigLayout}. Every
 * change is written to the config value at once, and the renderer reads it every frame, so the world behind this
 * screen updates live. The file is saved when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private final Screen parent;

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
                        (button, value) -> ClientConfig.SHADER_GLOW.set(value)));
        addRenderableWidget(CycleButton.onOffBuilder(ClientConfig.GLOW_ENABLED.get())
                .create(r.x(), r.glowToggle(), w, h, new TranslatableComponent("imclassicrender.config.glow"),
                        (button, value) -> ClientConfig.GLOW_ENABLED.set(value)));
        addRenderableWidget(new ValueSlider(r.x(), r.glowAlpha(), ClientConfig.GLOW_ALPHA, ConfigSchema.GLOW_ALPHA_MIN,
                ConfigSchema.GLOW_ALPHA_MAX, ConfigSchema.GLOW_ALPHA_STEP, "imclassicrender.config.glowAlpha", "%.2f"));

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
    }

    /** Puts every option back to its config default and rebuilds the widgets so they show the new values. */
    private void resetDefaults() {
        // 1.18.2 config values have no getDefault(); the spec is built from these same ConfigSchema defaults.
        ClientConfig.SHADER_GLOW.set(ConfigSchema.DEFAULT_SHADER_GLOW);
        ClientConfig.GLOW_ENABLED.set(ConfigSchema.DEFAULT_GLOW_ENABLED);
        ClientConfig.GLOW_ALPHA.set(ConfigSchema.DEFAULT_GLOW_ALPHA);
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

    /** Slider bound to a double config value with a fixed range and step. */
    private static final class ValueSlider extends AbstractSliderButton {
        private final ForgeConfigSpec.DoubleValue config;
        private final double min, max, step;
        private final String key, format;

        ValueSlider(int x, int y, ForgeConfigSpec.DoubleValue config, double min, double max, double step,
                    String key, String format) {
            super(x, y, ConfigLayout.WIDTH, ConfigLayout.HEIGHT, TextComponent.EMPTY,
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
            setMessage(new TranslatableComponent(key, String.format(java.util.Locale.ROOT, format, current())));
        }

        @Override
        protected void applyValue() {
            config.set(current());
        }
    }
}
