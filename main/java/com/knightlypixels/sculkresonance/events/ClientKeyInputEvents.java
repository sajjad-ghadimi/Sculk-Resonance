package com.knightlypixels.sculkresonance.events;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.network.SonicBoomPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = SculkResonance.MODID, value = Dist.CLIENT)
public class ClientKeyInputEvents {

    public static final String CATEGORY_TUTORIAL = "key.categories.sculkresonance";
    public static final KeyMapping SONIC_KEY = new KeyMapping(
            "key.sculkresonance.sonic_boom",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY_TUTORIAL
    );

    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.register(SONIC_KEY);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            while (SONIC_KEY.consumeClick()) {
                PacketDistributor.sendToServer(new SonicBoomPacket());
            }
        }
    }
}