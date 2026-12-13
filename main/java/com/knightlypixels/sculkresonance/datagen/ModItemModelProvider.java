package com.knightlypixels.sculkresonance.datagen;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SculkResonance.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.SCULK_FRAGMENT.get());
        basicItem(ModItems.SOUL_BOTTLE.get());
        basicItem(ModItems.SCULK_HELMET.get());
        basicItem(ModItems.SCULK_CHESTPLATE.get());
        basicItem(ModItems.SCULK_LEGGINGS.get());
        basicItem(ModItems.SCULK_BOOTS.get());
        basicItem(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get());

    }
}
