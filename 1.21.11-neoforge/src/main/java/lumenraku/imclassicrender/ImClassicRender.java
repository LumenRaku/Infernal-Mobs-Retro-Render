package lumenraku.imclassicrender;

import com.mojang.logging.LogUtils;
import lumenraku.imclassicrender.client.ClientSetup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/** Rendering-only mod: NeoForge only constructs it on the physical client. */
@Mod(value = ImClassicRender.MODID, dist = Dist.CLIENT)
public final class ImClassicRender {
    public static final String MODID = "imclassicrender";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ImClassicRender(IEventBus modBus, ModContainer container) {
        ClientSetup.init(modBus, container);
    }
}
