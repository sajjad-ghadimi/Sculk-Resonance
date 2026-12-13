package com.knightlypixels.sculkresonance.materials;

import com.knightlypixels.sculkresonance.SculkResonance;
import com.knightlypixels.sculkresonance.items.ModItems;
import net.minecraft.Util;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;
import java.util.List;

public class SculkArmorMaterial {
    public static final DeferredRegister<ArmorMaterial> P_ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, SculkResonance.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SCULK_ARMOR_MATERIAL =
            P_ARMOR_MATERIALS.register("sculk_armor", () -> {
                ArmorMaterial material = new ArmorMaterial(
                        Util.make(new EnumMap<>(ArmorItem.Type.class), (EnumMap<ArmorItem.Type, Integer> map) -> {
                            map.put(ArmorItem.Type.BOOTS, 5);
                            map.put(ArmorItem.Type.LEGGINGS, 8);
                            map.put(ArmorItem.Type.CHESTPLATE, 10);
                            map.put(ArmorItem.Type.HELMET, 5);
                        }),
                        ((ArmorMaterial) ArmorMaterials.NETHERITE.value()).enchantmentValue(),
                        ((ArmorMaterial) ArmorMaterials.NETHERITE.value()).equipSound(),
                        () -> Ingredient.of(Items.ECHO_SHARD),
                        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath("practice", "sculk_armor"))),
                        4.0F,
                        0.15F
                );
                return material;
            });

    public static void register(IEventBus modEventBus) {
        P_ARMOR_MATERIALS.register(modEventBus);
    }
}