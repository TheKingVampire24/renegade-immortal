package com.renegadeimmortal.client.renderer;

import com.renegadeimmortal.client.model.FlyingSwordModel;
import com.renegadeimmortal.entity.FlyingSwordEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FlyingSwordRenderer extends EntityRenderer<FlyingSwordEntity> {

    public FlyingSwordRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(FlyingSwordEntity entity) {
        return FlyingSwordModel.getTextureResource(entity);
    }

    @Override
    public void render(FlyingSwordEntity entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        if (entity.level().isClientSide() && entity.tickCount % 2 == 0) {
            entity.level().addParticle(ParticleTypes.ENCHANTED_HIT,
                    entity.getX(), entity.getY(), entity.getZ(), 0, 0, 0);
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}