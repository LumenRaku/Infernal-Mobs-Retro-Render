package lumenraku.imclassicrender.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.ConfigGuiHandler;
import net.minecraftforge.client.gui.OverlayRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Wires every client-side listener. Only ever loaded on the physical client. */
public final class ClientSetup {
    /** Opens the settings in game. Unbound by default so it never clashes; set it under Controls. */
    public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.imclassicrender.config",
            InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), "key.categories.imclassicrender");

    private ClientSetup() {}

    public static void init(IEventBus modBus) {
        // Oculus 1.18.2 internal classes used for native shader glow; any mismatch falls back quietly.
        IrisCompat.useInternalClasses(
                "net.coderbot.iris.block_rendering.BlockRenderingSettings",
                "net.coderbot.iris.shaderpack.materialmap.NamespacedId",
                "net.coderbot.iris.uniforms.CapturedRenderingState");
        IrisCompat.useIrisClass("net.coderbot.iris.Iris");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        ModLoadingContext.get().registerExtensionPoint(ConfigGuiHandler.ConfigGuiFactory.class,
                () -> new ConfigGuiHandler.ConfigGuiFactory((mc, parent) -> new ConfigScreen(parent)));
        modBus.addListener(ClientSetup::onClientSetup);

        IEventBus forgeBus = MinecraftForge.EVENT_BUS;
        forgeBus.addListener(ClassicGlowParticles::onRenderStage);
        forgeBus.addListener(GlowParticleSystem::onClientTick);
        forgeBus.addListener(ClientSetup::onClientTick);
        forgeBus.addListener(GlowParticleSystem::onLoggingOut);
        forgeBus.addListener(GlowParticleSystem::onRenderStage);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // 1.18.2 has no RegisterKeyMappingsEvent.
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(OPEN_CONFIG);
            OverlayRegistry.registerOverlayTop(ClassicBossBar.OVERLAY_NAME, ClassicBossBar::render);
        });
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
}
