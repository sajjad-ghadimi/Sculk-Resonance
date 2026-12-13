package com.knightlypixels.sculkresonance.datagen;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;

import java.util.concurrent.CompletableFuture;

public class ModItemTagProvider extends ItemTagsProvider {

    public ModItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, CompletableFuture.completedFuture(tag -> null), SculkResonance.MODID, null);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.MACE_ENCHANTABLE)
                .add(ModItems.SCULK_MACE.get());

        tag(ItemTags.DURABILITY_ENCHANTABLE)
                .add(ModItems.SCULK_MACE.get(), ModItems.SCULK_HELMET.get(), ModItems.SCULK_CHESTPLATE.get(), ModItems.SCULK_LEGGINGS.get(), ModItems.SCULK_BOOTS.get());

        tag(ItemTags.SWORD_ENCHANTABLE)
                .add(ModItems.SCULK_SWORD.get());

        tag(ItemTags.FOOT_ARMOR_ENCHANTABLE)
                .add(ModItems.SCULK_BOOTS.get());

        tag(ItemTags.HEAD_ARMOR_ENCHANTABLE)
                .add(ModItems.SCULK_HELMET.get());

        tag(ItemTags.CHEST_ARMOR_ENCHANTABLE)
                .add(ModItems.SCULK_CHESTPLATE.get());

        tag(ItemTags.LEG_ARMOR_ENCHANTABLE)
                .add(ModItems.SCULK_LEGGINGS.get());

        tag(ItemTags.WEAPON_ENCHANTABLE)
                .add(ModItems.SCULK_SWORD.get());

        tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
                .add(ModItems.SCULK_SWORD.get());

        tag(ItemTags.ARMOR_ENCHANTABLE)
                .add(ModItems.SCULK_HELMET.get(), ModItems.SCULK_CHESTPLATE.get(), ModItems.SCULK_LEGGINGS.get(), ModItems.SCULK_BOOTS.get());

    }
}