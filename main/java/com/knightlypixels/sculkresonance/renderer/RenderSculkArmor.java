package com.knightlypixels.sculkresonance.renderer;

import com.knightlypixels.sculkresonance.items.custom.ItemSculkArmor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class RenderSculkArmor extends GeoArmorRenderer<ItemSculkArmor> {
    public RenderSculkArmor() {
        super(new ModelSculkArmor());
    }

    @Override
    public void prepForRender(Entity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> baseModel) {
        final Minecraft mc = Minecraft.getInstance();

        // اگر مقادیری نال فرستاده شدند، به جای ریترن کردن، مقادیر امن جایگزین می‌کنیم
        if (entity == null) {
            entity = mc.player;
        }
        if (slot == null) {
            if (stack != null && stack.getItem() instanceof ArmorItem armorItem) {
                slot = armorItem.getEquipmentSlot();
            } else {
                slot = EquipmentSlot.CHEST;
            }
        }
        if (baseModel == null) {
            baseModel = new HumanoidModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        }

        // فراخوانی متد اصلی با مقادیر کاملاً ایمن و غیرنال
        super.prepForRender(entity, stack, slot, baseModel);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int colour) {
        // ۱. اگر زرهِ ماد ما در این پشته قرار ندارد، اصلاً رندر نکن تا مدل‌های فیک ظاهر نشوند
        if (this.currentStack == null || !(this.currentStack.getItem() instanceof ItemSculkArmor)) {
            return;
        }

        // ۲. چک‌های امنیتی برای جلوگیری از هرگونه NullPointerException در سوم‌شخص
        if (this.currentEntity == null) {
            this.currentEntity = Minecraft.getInstance().player;
        }
        if (this.baseModel == null) {
            this.baseModel = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        }
        if (this.animatable == null && this.currentStack.getItem() instanceof ItemSculkArmor sculkArmor) {
            this.animatable = sculkArmor;
        }

        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, colour);
    }
}