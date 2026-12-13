package com.knightlypixels.sculkresonance.datagen;

import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput recipeOutput) {

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SOUL_BOTTLE.get(), 8)
                .pattern("AAA")
                .pattern("ABA")
                .pattern("AAA")
                .define('A', Items.GLASS_BOTTLE)
                .define('B', ModItems.SCULK_FRAGMENT.get())
                .unlockedBy("has_sculk_fragment", has(ModItems.SCULK_FRAGMENT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCULK_SWORD.get())
                .pattern("B")
                .pattern("B")
                .pattern("A")
                .define('A', Items.NETHERITE_INGOT)
                .define('B', ModItems.SCULK_FRAGMENT.get())
                .unlockedBy("has_sculk_fragment", has(ModItems.SCULK_FRAGMENT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCULK_MACE.get())
                .pattern("BCB")
                .pattern(" A ")
                .pattern(" D ")
                .define('A', Items.NETHERITE_INGOT)
                .define('B', ModItems.SCULK_FRAGMENT.get())
                .define('C', Items.HEAVY_CORE)
                .define('D', Items.BREEZE_ROD)
                .unlockedBy("has_sculk_fragment", has(ModItems.SCULK_FRAGMENT.get())).save(recipeOutput);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get())
                .pattern(" B ")
                .pattern("BAB")
                .pattern(" B ")
                .define('A', Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE)
                .define('B', Items.ECHO_SHARD)
                .unlockedBy("has_sculk_fragment", has(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get())).save(recipeOutput);

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get()),
                        Ingredient.of(Items.NETHERITE_HELMET),
                        Ingredient.of(ModItems.SCULK_FRAGMENT.get()),
                        RecipeCategory.COMBAT,
                        ModItems.SCULK_HELMET.get()
                ).unlocks("has_silence_trim", this.has(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.knightlypixels.sculkresonance.SculkResonance.MODID, "netherite_to_sculk_helmet"));

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get()),
                        Ingredient.of(Items.NETHERITE_CHESTPLATE),
                        Ingredient.of(ModItems.SCULK_FRAGMENT.get()),
                        RecipeCategory.COMBAT,
                        ModItems.SCULK_CHESTPLATE.get()
                ).unlocks("has_sculk_fragment", this.has(ModItems.SCULK_FRAGMENT.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.knightlypixels.sculkresonance.SculkResonance.MODID, "netherite_to_sculk_chestplate"));

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get()),
                        Ingredient.of(Items.NETHERITE_LEGGINGS),
                        Ingredient.of(ModItems.SCULK_FRAGMENT.get()),
                        RecipeCategory.COMBAT,
                        ModItems.SCULK_LEGGINGS.get()
                ).unlocks("has_sculk_fragment", this.has(ModItems.SCULK_FRAGMENT.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.knightlypixels.sculkresonance.SculkResonance.MODID, "netherite_to_sculk_leggings"));

        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(ModItems.SCULK_UPGRADE_SMITHING_TEMPLATE.get()),
                        Ingredient.of(Items.NETHERITE_BOOTS),
                        Ingredient.of(ModItems.SCULK_FRAGMENT.get()),
                        RecipeCategory.COMBAT,
                        ModItems.SCULK_BOOTS.get()
                ).unlocks("has_sculk_fragment", this.has(ModItems.SCULK_FRAGMENT.get()))
                .save(recipeOutput, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.knightlypixels.sculkresonance.SculkResonance.MODID, "netherite_to_sculk_boots"));
    }
}