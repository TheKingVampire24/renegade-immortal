package com.renegadeimmortal.client.model;

import com.renegadeimmortal.entity.SpiritBeastEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

// GeckoLib model - only loaded when GeckoLib is present at runtime
@OnlyIn(Dist.CLIENT)
public class SpiritBeastModel {
    public static ResourceLocation getModelResource(SpiritBeastEntity animatable) {
        return new ResourceLocation("renegadeimmortal", "geo/spirit_beast.geo.json");
    }

    public static ResourceLocation getTextureResource(SpiritBeastEntity animatable) {
        com.renegadeimmortal.entity.SpiritBeastEntity.BeastType type = animatable.getBeastType();
        return switch (type) {
            case SPIRIT -> new ResourceLocation("renegadeimmortal", "textures/entity/spirit_beast_spirit.png");
            case ANCIENT -> new ResourceLocation("renegadeimmortal", "textures/entity/spirit_beast_ancient.png");
            default -> new ResourceLocation("renegadeimmortal", "textures/entity/spirit_beast.png");
        };
    }

    public static ResourceLocation getAnimationResource(SpiritBeastEntity animatable) {
        return new ResourceLocation("renegadeimmortal", "animations/spirit_beast.animation.json");
    }
}
