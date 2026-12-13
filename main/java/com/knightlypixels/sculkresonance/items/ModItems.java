package com.knightlypixels.sculkresonance.items;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.custom.ItemSculkArmor;
import com.knightlypixels.sculkresonance.items.custom.SculkMace;
import com.knightlypixels.sculkresonance.items.custom.SculkSoulBottleItem;
import com.knightlypixels.sculkresonance.items.custom.SculkSword;
import com.knightlypixels.sculkresonance.materials.SculkToolTiers;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SculkResonance.MODID);

    public static final DeferredItem<Item> SCULK_HELMET = ITEMS.register("sculk_helmet",
            () -> new ItemSculkArmor(
                    ArmorItem.Type.HELMET,
                    new Item.Properties().rarity(Rarity.EPIC).durability(507)
            ){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Grants immunity to Darkness effect").withStyle(ChatFormatting.GREEN));
                    Component keyComponent = com.knightlypixels.sculkresonance.events.ClientKeyInputEvents.SONIC_KEY.getTranslatedKeyMessage();
                    tooltipComponents.add(Component.literal("Full Set Bonus: Press '").append(keyComponent)
                            .append("' to unleash a powerful sonic boom").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("that obliterates everything in its path").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("and deals heavy damage to targets while inflicting Weakness and Slowness").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 35 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredItem<Item> SCULK_CHESTPLATE = ITEMS.register("sculk_chestplate",
            () -> new ItemSculkArmor(
                    ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().rarity(Rarity.EPIC).durability(692)
            ){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Absorbs souls from defeated mobs").withStyle(ChatFormatting.GREEN));
                    Component keyComponent = com.knightlypixels.sculkresonance.events.ClientKeyInputEvents.SONIC_KEY.getTranslatedKeyMessage();
                    tooltipComponents.add(Component.literal("Full Set Bonus: Press '").append(keyComponent)
                            .append("' to unleash a powerful sonic boom").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("that obliterates everything in its path").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("and deals heavy damage to targets while inflicting Weakness and Slowness").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 35 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredItem<Item> SCULK_LEGGINGS = ITEMS.register("sculk_leggings",
            () -> new ItemSculkArmor(
                    ArmorItem.Type.LEGGINGS,
                    new Item.Properties().rarity(Rarity.EPIC).durability(655)
            ){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Increases dropped experience by 50%").withStyle(ChatFormatting.GREEN));
                    Component keyComponent = com.knightlypixels.sculkresonance.events.ClientKeyInputEvents.SONIC_KEY.getTranslatedKeyMessage();
                    tooltipComponents.add(Component.literal("Full Set Bonus: Press '").append(keyComponent)
                            .append("' to unleash a powerful sonic boom").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("that obliterates everything in its path").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("and deals heavy damage to targets while inflicting Weakness and Slowness").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 35 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredItem<Item> SCULK_BOOTS = ITEMS.register("sculk_boots",
            () -> new ItemSculkArmor(
                    ArmorItem.Type.BOOTS,
                    new Item.Properties().rarity(Rarity.EPIC).durability(581)
            ){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Increases movement speed by 40% while on Sculk blocks").withStyle(ChatFormatting.GREEN));
                    Component keyComponent = com.knightlypixels.sculkresonance.events.ClientKeyInputEvents.SONIC_KEY.getTranslatedKeyMessage();
                    tooltipComponents.add(Component.literal("Full Set Bonus: Press '").append(keyComponent)
                            .append("' to unleash a powerful sonic boom").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("that obliterates everything in its path").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("and deals heavy damage to targets while inflicting Weakness and Slowness").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 35 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredItem<Item> SCULK_SWORD = ITEMS.register("sculk_sword",
            () -> new SculkSword(
                    SculkToolTiers.SCULK_TIER,
                    new Item.Properties().rarity(Rarity.EPIC).attributes(
                            SwordItem.createAttributes(SculkToolTiers.SCULK_TIER, 7, -2.6F)
                                    .withModifierAdded(
                                            Attributes.ENTITY_INTERACTION_RANGE,
                                            new AttributeModifier(
                                                    ResourceLocation.fromNamespaceAndPath("sculkresonance", "weapon_reach"),
                                                    0.5D,
                                                    AttributeModifier.Operation.ADD_VALUE
                                            ),
                                            EquipmentSlotGroup.MAINHAND
                                    )
                    )
            ){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Critical hits inflict Darkness on the target").withStyle(ChatFormatting.GREEN));
                    tooltipComponents.add(Component.literal("Right-click to dash forward and gain brief invulnerability").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("While damaging nearby entities").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("inflicting Slowness and Weakness on them").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 10 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static final DeferredItem<Item> SCULK_MACE = ITEMS.register("sculk_mace",
            () -> new SculkMace(new Item.Properties().rarity(Rarity.EPIC)
                    .durability(600)
                    .fireResistant()
                    .attributes(AxeItem.createAttributes(SculkToolTiers.SCULK_TIER, 9, -3.4F))){
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Just like the normal Mace, but with a few more abilities:").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
                    tooltipComponents.add(Component.literal("Smash attacks mend your equipment based on the amount of damage").withStyle(ChatFormatting.GREEN));
                    tooltipComponents.add(Component.literal("Smash attacks and critical hits inflict Darkness on the target").withStyle(ChatFormatting.GREEN));
                    tooltipComponents.add(Component.literal("Right-click to deal area-of-effect damage to nearby enemies,").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("inflicting Slowness and Weakness on them").withStyle(ChatFormatting.GOLD));
                    tooltipComponents.add(Component.literal("Cost: 15 Souls").withStyle(ChatFormatting.YELLOW));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            });

    public static final DeferredItem<Item> SCULK_FRAGMENT = ITEMS.register("sculk_fragment",
            () -> new Item(new Item.Properties()));

    public static final DeferredItem<Item> SOUL_BOTTLE = ITEMS.register("soul_bottle",
            () -> new SculkSoulBottleItem(new Item.Properties()));

    public static final DeferredItem<Item> SCULK_UPGRADE_SMITHING_TEMPLATE = ITEMS.register("sculk_upgrade_smithing_template",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)) {
                @Override
                public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
                    tooltipComponents.add(Component.literal("Sculk Upgrade").withStyle(ChatFormatting.GRAY));
                    tooltipComponents.add(Component.empty());
                    tooltipComponents.add(Component.literal("Applies to:").withStyle(ChatFormatting.BLUE));
                    tooltipComponents.add(Component.literal("  Netherite Equipment").withStyle(ChatFormatting.GRAY));
                    tooltipComponents.add(Component.literal("Ingredients:").withStyle(ChatFormatting.BLUE));
                    tooltipComponents.add(Component.literal("  Sculk Fragment").withStyle(ChatFormatting.GRAY));
                    super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                }
            }
    );

    public static void register(IEventBus eventBus){
        ITEMS.register(eventBus);
    }
}