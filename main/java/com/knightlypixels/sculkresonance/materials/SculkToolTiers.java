package com.knightlypixels.sculkresonance.materials;

import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public class SculkToolTiers {


    public static final Tier SCULK_TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            2231,
            9.0F,
            4.0F,
            15,
            () -> Ingredient.of(Items.ECHO_SHARD)
    );
}