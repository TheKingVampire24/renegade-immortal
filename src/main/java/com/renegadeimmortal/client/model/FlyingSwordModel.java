package com.renegadeimmortal.client.model;

import com.renegadeimmortal.entity.FlyingSwordEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class FlyingSwordModel {
    public static ResourceLocation getModelResource(FlyingSwordEntity animatable) {
        return new ResourceLocation("renegadeimmortal", "geo/flying_sword.geo.json");
    }

    public static ResourceLocation getTextureResource(FlyingSwordEntity animatable) {
        int tier = animatable.getSwordTier();
        if (tier >= 4) {
            return new ResourceLocation("renegadeimmortal", "textures/entity/flying_sword_nascent.png");
        } else if (tier >= 2) {
            return new ResourceLocation("renegadeimmortal", "textures/entity/flying_sword_core.png");
        }
        return new ResourceLocation("renegadeimmortal", "textures/entity/flying_sword.png");
    }

    public static ResourceLocation getAnimationResource(FlyingSwordEntity animatable) {
        return new ResourceLocation("renegadeimmortal", "animations/flying_sword.animation.json");
    }
}
