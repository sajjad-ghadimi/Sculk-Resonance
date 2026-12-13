package com.knightlypixels.sculkresonance.soulbar;


import com.knightlypixels.sculkresonance.SculkResonance;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = SculkResonance.MODID, bus = Bus.GAME, value = Dist.CLIENT)
public class SoulBarOverlay {

    private static final ResourceLocation TEXTURE_EMPTY =
            ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "textures/soul_bar_empty.png");
    private static final ResourceLocation TEXTURE_FULL =
            ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "textures/soul_bar_full.png");

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.isPaused()) {
            PlayerSoulData soulData = mc.player.getData(ModAttachmentTypes.PLAYER_SOUL);
            soulData.clientTick();
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiLayerEvent.Post event) {
        if (event.getName().equals(VanillaGuiLayers.HOTBAR)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;

            PlayerSoulData soulData = mc.player.getData(ModAttachmentTypes.PLAYER_SOUL);

            if (!soulData.shouldRender()) {
                return;
            }

            GuiGraphics guiGraphics = event.getGuiGraphics();
            int width = mc.getWindow().getGuiScaledWidth();
            int height = mc.getWindow().getGuiScaledHeight();

            int x = width / 2 + 95;
            int barWidth = 12;
            int barHeight = 55;
            int y = height - barHeight;

            int textureWidth = 20;
            int textureHeight = 120;

            int soul = soulData.getSoul();
            int filledHeight = (int) ((soul / 100.0f) * barHeight);

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            guiGraphics.blit(TEXTURE_EMPTY,
                    x, y,
                    barWidth, barHeight,
                    0, 0,
                    textureWidth, textureHeight,
                    textureWidth, textureHeight);

            if (filledHeight > 0) {
                float scale = (float) textureHeight / barHeight;
                int textureFilledHeight = (int) (filledHeight * scale);
                int textureYOffset = textureHeight - textureFilledHeight;

                int renderY = y + (barHeight - filledHeight);

                guiGraphics.blit(TEXTURE_FULL,
                        x, renderY,
                        barWidth, filledHeight,
                        0, textureYOffset,
                        textureWidth, textureFilledHeight,
                        textureWidth, textureHeight);
            }

            RenderSystem.disableBlend();
        }
    }
}