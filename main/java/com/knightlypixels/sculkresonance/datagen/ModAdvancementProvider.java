package com.knightlypixels.sculkresonance.datagen;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.advancements.critereon.RecipeCraftedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.AdvancementProvider;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class ModAdvancementProvider extends AdvancementProvider {

    public ModAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper existingFileHelper) {
        super(output, registries, existingFileHelper, List.of(new Generator()));
    }

    private static class Generator implements AdvancementGenerator {
        @Override
        public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {

            AdvancementHolder rootAdvancement = Advancement.Builder.advancement()
                    .display(
                            ModItems.SCULK_FRAGMENT.get(),
                            Component.translatable("advancement.sculk_resonance.root_advancement.title"),
                            Component.translatable("advancement.sculk_resonance.root_advancement.description"),
                            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/sculk.png"),
                            AdvancementType.TASK,
                            true, false, false
                    )
                    .addCriterion("rootadvancement", PlayerTrigger.TriggerInstance.tick())
                    .save(saver, SculkResonance.MODID + ":rootadvancement");

            // First advancement: collect your first sculk fragment
            AdvancementHolder wardenSlayer = Advancement.Builder.advancement()
                    .parent(rootAdvancement)
                    .display(
                            ModItems.SCULK_FRAGMENT.get(),
                            Component.translatable("advancement.sculk_resonance.warden_slayer.title"),
                            Component.translatable("advancement.sculk_resonance.warden_slayer.description"),
                            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/sculk.png"),
                            AdvancementType.TASK,
                            true, true, false
                    )
                    .addCriterion("has_sculk_fragment", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SCULK_FRAGMENT.get()))
                    .save(saver, SculkResonance.MODID + ":warden_slayer");

            // Second advancement: use sculk fragments to create something
            AdvancementHolder forgedInTheDark = Advancement.Builder.advancement()
                    .parent(wardenSlayer)
                    .display(
                            ModItems.SCULK_LEGGINGS.get(),
                            Component.translatable("advancement.sculk_resonance.forged_in_the_dark.title"),
                            Component.translatable("advancement.sculk_resonance.forged_in_the_dark.description"),
                            null,
                            AdvancementType.TASK,
                            true, true, false
                    )
                    .addCriterion("sculk_mace", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "sculk_mace")))
                    .addCriterion("sculk_sword", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "sculk_sword")))
                    .addCriterion("netherite_to_sculk_helmet", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "netherite_to_sculk_helmet")))
                    .addCriterion("netherite_to_sculk_chestplate", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "netherite_to_sculk_chestplate")))
                    .addCriterion("netherite_to_sculk_leggings", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "netherite_to_sculk_leggings")))
                    .addCriterion("netherite_to_sculk_boots", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "netherite_to_sculk_boots")))
                    .requirements(AdvancementRequirements.anyOf(List.of(
                            "sculk_mace", "sculk_sword",
                            "netherite_to_sculk_helmet", "netherite_to_sculk_chestplate",
                            "netherite_to_sculk_leggings", "netherite_to_sculk_boots"
                    )))
                    .save(saver, SculkResonance.MODID + ":forged_in_the_dark");

            // Third advancement: fill your soul bar by killing a mob
            AdvancementHolder thatsALotOfSouls = Advancement.Builder.advancement()
                    .parent(wardenSlayer)
                    .display(
                            ModItems.SCULK_CHESTPLATE.get(),
                            Component.translatable("advancement.sculk_resonance.thats_a_lot_of_souls.title"),
                            Component.translatable("advancement.sculk_resonance.thats_a_lot_of_souls.description"),
                            null,
                            AdvancementType.TASK,
                            true, true, false
                    )
                    .addCriterion("thats_a_lot_of_souls", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, SculkResonance.MODID + ":thats_a_lot_of_souls");

            // Fourth advancement: craft soul bottles
            AdvancementHolder justInCase = Advancement.Builder.advancement()
                    .parent(thatsALotOfSouls)
                    .display(
                            ModItems.SOUL_BOTTLE.get(),
                            Component.translatable("advancement.sculk_resonance.just_in_case.title"),
                            Component.translatable("advancement.sculk_resonance.just_in_case.description"),
                            null,
                            AdvancementType.TASK,
                            true, true, false
                    )
                    .addCriterion("just_in_case", RecipeCraftedTrigger.TriggerInstance.craftedItem(ResourceLocation.fromNamespaceAndPath(SculkResonance.MODID, "soul_bottle")))
                    .save(saver, SculkResonance.MODID + ":just_in_case");

            // Fifth advancement: get a full set of sculk armor
            AdvancementHolder miniWarden = Advancement.Builder.advancement()
                    .parent(forgedInTheDark)
                    .display(
                            ModItems.SCULK_BOOTS.get(),
                            Component.translatable("advancement.sculk_resonance.mini_warden.title"),
                            Component.translatable("advancement.sculk_resonance.mini_warden.description"),
                            null,
                            AdvancementType.CHALLENGE,
                            true, true, false
                    )
                    .addCriterion("has_sculk_helmet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SCULK_HELMET.get()))
                    .addCriterion("has_sculk_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SCULK_CHESTPLATE.get()))
                    .addCriterion("has_sculk_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SCULK_LEGGINGS.get()))
                    .addCriterion("has_sculk_boots", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SCULK_BOOTS.get()))
                    .save(saver, SculkResonance.MODID + ":mini_warden");

            // Sixth advancement: obliterate a warden with a sonic boom (Taste Your Own Medicine)
            AdvancementHolder TasteYourOwnMedicine = Advancement.Builder.advancement()
                    .parent(miniWarden)
                    .display(
                            ModItems.SCULK_HELMET.get(),
                            Component.translatable("advancement.sculk_resonance.taste_your_own_medicine.title"),
                            Component.translatable("advancement.sculk_resonance.taste_your_own_medicine.description"),
                            null,
                            AdvancementType.GOAL,
                            true, true, false
                    )
                    .addCriterion("taste_your_own_medicine", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, SculkResonance.MODID + ":taste_your_own_medicine");

            // Seventh advancement: mend your equipment 50 points (Who Needs Mending!)
            AdvancementHolder whoNeedsMending = Advancement.Builder.advancement()
                    .parent(forgedInTheDark)
                    .display(
                            ModItems.SCULK_MACE.get(),
                            Component.translatable("advancement.sculk_resonance.who_needs_mending.title"),
                            Component.translatable("advancement.sculk_resonance.who_needs_mending.description"),
                            null,
                            AdvancementType.CHALLENGE,
                            true, true, false
                    )
                    .addCriterion("who_needs_mending", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, SculkResonance.MODID + ":who_needs_mending");

            // Eighth advancement: kill a phantom with sonic dash while flying with elytra (Anti-Air Protocol)
            AdvancementHolder antiAirProtocol = Advancement.Builder.advancement()
                    .parent(forgedInTheDark)
                    .display(
                            ModItems.SCULK_SWORD.get(),
                            Component.translatable("advancement.sculk_resonance.anti_air_protocol.title"),
                            Component.translatable("advancement.sculk_resonance.anti_air_protocol.description"),
                            null,
                            AdvancementType.GOAL,
                            true, true, false
                    )
                    .addCriterion("anti_air_protocol", CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()))
                    .save(saver, SculkResonance.MODID + ":anti_air_protocol");
        }
    }
}