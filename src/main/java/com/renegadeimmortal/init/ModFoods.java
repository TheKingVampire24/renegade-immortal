package com.renegadeimmortal.init;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

public class ModFoods {
    public static final FoodProperties QI_RECOVERY = new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.6f)
            .alwaysEat()
            .build();

    public static final FoodProperties BREAKTHROUGH = new FoodProperties.Builder()
            .nutrition(6)
            .saturationMod(0.8f)
            .alwaysEat()
            .build();

    public static final FoodProperties HEART_DEMON = new FoodProperties.Builder()
            .nutrition(4)
            .saturationMod(0.5f)
            .alwaysEat()
            .build();

    public static final FoodProperties KARMA_CLEANSING = new FoodProperties.Builder()
            .nutrition(8)
            .saturationMod(1.0f)
            .alwaysEat()
            .build();
}