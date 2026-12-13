package com.knightlypixels.sculkresonance.items;

import com.knightlypixels.sculkresonance.SculkResonance;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SculkResonance.MODID);

    public static final Supplier<CreativeModeTab> SCULK_RESONANCE_ITEMS_TAB = CREATIVE_MODE_TAB.register("sculkresonance_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.SCULK_FRAGMENT.get()))
                    .title(Component.translatable("creativetab.sculkresonance.sculk_resonance_items"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SCULK_FRAGMENT);
                        output.accept(ModItems.SCULK_HELMET);
                        output.accept(ModItems.SCULK_CHESTPLATE);
                        output.accept(ModItems.SCULK_LEGGINGS);
                        output.accept(ModItems.SCULK_BOOTS);
                        output.accept(ModItems.SCULK_SWORD);
                        output.accept(ModItems.SCULK_MACE);
                        output.accept(ModItems.SOUL_BOTTLE);
                        output.accept(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE);
                    }).build());


    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
