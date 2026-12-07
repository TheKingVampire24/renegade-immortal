package com.renegadeimmortal.client.renderer;

import com.renegadeimmortal.client.model.SpiritBeastModel;
import com.renegadeimmortal.entity.SpiritBeastEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SpiritBeastRenderer extends EntityRenderer<SpiritBeastEntity> {

    public SpiritBeastRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(SpiritBeastEntity entity) {
        return SpiritBeastModel.getTextureResource(entity);
    }

    @Override
    public void render(SpiritBeastEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}