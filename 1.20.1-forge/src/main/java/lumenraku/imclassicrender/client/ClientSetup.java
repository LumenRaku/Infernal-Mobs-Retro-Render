package lumenraku.imclassicrender.client;

import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Wires every client-side listener. Only ever loaded on the physical client. */
public final class ClientSetup {
    /** Opens the settings in game. Unbound by default so it never clashes; set it under Controls. */
    public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.imclassicrender.config",
            InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "key.categories.imclassicrender");

    private ClientSetup() {}

    public static void init(IEventBus modBus) {
        // Oculus 1.20.1 (1.8.x) internal classes used for native shader glow; any mismatch falls back quietly.
        IrisCompat.useInternalClasses(
                "net.irisshaders.iris.shaderpack.materialmap.WorldRenderingSettings",
                "net.irisshaders.iris.shaderpack.materialmap.NamespacedId",
                "net.irisshaders.iris.uniforms.CapturedRenderingState");
        IrisCompat.useIrisClass("net.irisshaders.iris.Iris");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> new ConfigScreen(parent)));
        modBus.addListener(ClientSetup::onRegisterKeys);
        modBus.addListener(ClientSetup::onClientSetup);
        modBus.addListener(ClientSetup::onRegisterOverlays);

        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addListener(OverlaySuppressor::onOverlayPre);
        forgeBus.addListener(ClassicGlowParticles::onRenderStage);
        forgeBus.addListener(GlowParticleSystem::onClientTick);
        forgeBus.addListener(ClientSetup::onClientTick);
        forgeBus.addListener(GlowParticleSystem::onLoggingOut);
        forgeBus.addListener(GlowParticleSystem::onRenderStage);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CONFIG);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_CONFIG.consumeClick()) {
            if (mc.screen == null) {
                mc.setScreen(new ConfigScreen(null));
            }
        }
    }

    private static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll(ClassicBossBar.OVERLAY_ID, ClassicBossBar::render);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(OverlaySuppressor::verifyTargetsExist);
    }
}
