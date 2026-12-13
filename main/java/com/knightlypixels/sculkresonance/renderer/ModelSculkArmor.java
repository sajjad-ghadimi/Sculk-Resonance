package com.knightlypixels.sculkresonance.renderer;

import com.knightlypixels.sculkresonance.items.custom.ItemSculkArmor;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ModelSculkArmor extends GeoModel<ItemSculkArmor> {

    @Override
    public ResourceLocation getModelResource(ItemSculkArmor animatable) {
        return ResourceLocation.fromNamespaceAndPath("sculkresonance", "geo/sculk_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(ItemSculkArmor animatable) {
        return ResourceLocation.fromNamespaceAndPath("sculkresonance", "textures/sculk_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(ItemSculkArmor animatable) {
        return ResourceLocation.fromNamespaceAndPath("sculkresonance", "animations/sculk_blast.animation.json");
    }

    @Override
    public RenderType getRenderType(ItemSculkArmor animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }
}