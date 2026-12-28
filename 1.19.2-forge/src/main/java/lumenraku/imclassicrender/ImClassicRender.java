package lumenraku.imclassicrender;

import com.mojang.logging.LogUtils;
import lumenraku.imclassicrender.client.ClientSetup;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(ImClassicRender.MODID)
public final class ImClassicRender {
    public static final String MODID = "imclassicrender";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ImClassicRender() {
        // Rendering-only mod: on a dedicated server nothing is registered.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
