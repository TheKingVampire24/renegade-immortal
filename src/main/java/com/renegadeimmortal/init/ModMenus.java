package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.menu.CultivationChamberMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, RenegadeImmortal.MODID);

    public static final RegistryObject<MenuType<CultivationChamberMenu>> CULTIVATION_CHAMBER =
            MENUS.register("cultivation_chamber",
                    () -> net.minecraftforge.common.extensions.IForgeMenuType.create(CultivationChamberMenu::new));
}