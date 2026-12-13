package com.knightlypixels.sculkresonance.events;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.renderer.SoulOrbRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public class ModClientEvents {

    @EventBusSubscriber(modid = SculkResonance.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModBusClientEvents {

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.SONIC_ATTACK.get(), NoopRenderer::new);

            event.registerEntityRenderer(ModEntities.SONIC_DASH.get(), NoopRenderer::new);

            event.registerEntityRenderer(ModEntities.SONIC_SLAM.get(), NoopRenderer::new);

            event.registerEntityRenderer(ModEntities.SCULK_SOUL_ORB.get(), SoulOrbRenderer::new);
        }
    }
}