package com.knightlypixels.sculkresonance;

import com.knightlypixels.sculkresonance.entities.ModEntities;
import com.knightlypixels.sculkresonance.items.ModCreativeModeTabs;
import com.knightlypixels.sculkresonance.items.ModItems;
import com.knightlypixels.sculkresonance.loots.ModLootModifiers;
import com.knightlypixels.sculkresonance.materials.SculkArmorMaterial;
import com.knightlypixels.sculkresonance.network.SonicBoomPacket;
import com.knightlypixels.sculkresonance.network.SyncPlayerSoulPacket;
import com.knightlypixels.sculkresonance.soulbar.ModAttachmentTypes;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(SculkResonance.MODID)
public class SculkResonance {
    public static final String MODID = "sculkresonance";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SculkResonance(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        modEventBus.addListener(this::registerPayloads);

        // Register ourselves for server and other game events we are interested in.
        NeoForge.EVENT_BUS.register(this);

        ModItems.register(modEventBus);
        ModAttachmentTypes.register(modEventBus);
        ModEntities.register(modEventBus);
        SculkArmorMaterial.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        ModCreativeModeTabs.register(modEventBus);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    // متد ثبت پکت‌های شبکه (هر دو جهت C2S و S2C)
    private void registerPayloads(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToServer(
                SonicBoomPacket.TYPE,
                SonicBoomPacket.STREAM_CODEC,
                SonicBoomPacket::handle
        );

        registrar.playToClient(
                SyncPlayerSoulPacket.TYPE,
                SyncPlayerSoulPacket.STREAM_CODEC,
                SyncPlayerSoulPacket::handle
        );
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {

    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }
}