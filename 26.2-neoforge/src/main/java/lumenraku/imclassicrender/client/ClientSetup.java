package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

/** Wires every client-side listener. Only ever loaded on the physical client. */
public final class ClientSetup {
    private static final KeyMapping.Category KEY_CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath("imclassicrender", "main"));
    /** Opens the settings in game. Unbound by default so it never clashes; set it under Controls. */
    public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.imclassicrender.config",
            InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), KEY_CATEGORY);

    private ClientSetup() {}

    public static void init(IEventBus modBus, ModContainer container) {
        // Iris 26.2 internal classes used for native shader glow; same paths as Oculus 1.20.1.
        IrisCompat.useInternalClasses(
                "net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings",
                "net.irisshaders.iris.shaderpack.materialmap.NamespacedId",
                "net.irisshaders.iris.uniforms.CapturedRenderingState");
        IrisCompat.useIrisClass("net.irisshaders.iris.Iris");
        container.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, (c, parent) -> new ConfigScreen(parent));
        modBus.addListener(ClientSetup::onRegisterKeys);
        modBus.addListener(ClientSetup::onRegisterLayers);

        IEventBus gameBus = NeoForge.EVENT_BUS;
        gameBus.addListener(OverlaySuppressor::onLayerPre);
        gameBus.addListener(ClassicGlowParticles::onExtract);
        gameBus.addListener(GlowParticleSystem::onClientTick);
        gameBus.addListener(GlowParticleSystem::onLoggingOut);
        gameBus.addListener(GlowParticleSystem::onSubmitGeometry);
        gameBus.addListener(ClientSetup::onClientTick);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        event.register(OPEN_CONFIG);
    }

    private static void onRegisterLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(ClassicBossBar.LAYER_ID, ClassicBossBar::render);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_CONFIG.consumeClick()) {
            if (mc.gui.screen() == null) {
                mc.gui.setScreen(new ConfigScreen(null));
            }
        }
    }
}
