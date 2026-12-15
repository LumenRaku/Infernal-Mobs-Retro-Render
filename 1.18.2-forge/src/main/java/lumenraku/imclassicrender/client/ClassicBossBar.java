package lumenraku.imclassicrender.client;

import atomicstryker.infernalmobs.common.InfernalMobsCore;
import atomicstryker.infernalmobs.common.MobModifier;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import lumenraku.imclassicrender.mixin.BossHealthOverlayAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.gui.ForgeIngameGui;

/** The 1.12.2 Infernal Mobs health bar, drawn from {@link BossBarModel} with the pink row of bars.png. */
public final class ClassicBossBar {
    public static final String OVERLAY_NAME = "Infernal Mobs Retro Render Boss Bar";
    private static final ResourceLocation BARS = new ResourceLocation("textures/gui/bars.png");

    private ClassicBossBar() {}

    public static void render(ForgeIngameGui gui, PoseStack poseStack, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || InfernalMobsCore.instance().getIsHealthBarDisabled()) {
            return;
        }
        LivingEntity target = TargetTracker.update(partialTick);
        if (target == null) {
            return;
        }
        MobModifier mod = InfernalMobsCore.getMobModifiers(target);
        if (mod == null) {
            return;
        }

        int vanillaBars = ((BossHealthOverlayAccessor) mc.gui.getBossOverlay()).imclassicrender$getEvents().size();
        BossBarModel.Frame frame = BossBarModel.layout(width, height, vanillaBars, mod.getActualHealth(target),
                mod.getActualMaxHealth(target), mod.getEntityDisplayName(target), mod.getDisplayNames());
        if (frame == null) {
            return;
        }

        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.setShaderTexture(0, BARS);
        gui.blit(poseStack, frame.x(), frame.baseY(), 0, 0, BossBarLayout.WIDTH, BossBarLayout.HEIGHT);
        if (frame.fill() > 0) {
            gui.blit(poseStack, frame.x(), frame.baseY(), 0, BossBarLayout.HEIGHT, frame.fill(), BossBarLayout.HEIGHT);
        }

        Font font = mc.font;
        for (BossBarModel.Line line : frame.lines()) {
            font.drawShadow(poseStack, line.text(), width / 2 - font.width(line.text()) / 2, line.y(), line.color());
        }
    }
}
