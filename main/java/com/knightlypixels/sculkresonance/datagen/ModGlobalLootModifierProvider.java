package com.knightlypixels.sculkresonance.datagen;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import com.knightlypixels.sculkresonance.loots.AddItemModifier;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, SculkResonance.MODID);
    }

    @Override
    protected void start() {
        this.add("sculk_fragment_from_warden",
                new AddItemModifier(new LootItemCondition[] {
                        LootTableIdCondition.builder(ResourceLocation.withDefaultNamespace("entities/warden")).build()
                }, ModItems.SCULK_FRAGMENT.get()));
    }
}