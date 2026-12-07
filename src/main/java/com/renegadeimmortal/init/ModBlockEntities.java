package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.block.SpiritGatheringArrayBlock;
import com.renegadeimmortal.block.FormationFlagBlock;
import com.renegadeimmortal.block.CultivationChamberBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RenegadeImmortal.MODID);

    public static final RegistryObject<BlockEntityType<SpiritGatheringArrayBlock.SpiritGatheringArrayBlockEntity>> SPIRIT_GATHERING_ARRAY =
            BLOCK_ENTITIES.register("spirit_gathering_array",
                    () -> BlockEntityType.Builder.of(SpiritGatheringArrayBlock.SpiritGatheringArrayBlockEntity::new,
                            ModBlocks.SPIRIT_GATHERING_ARRAY.get(),
                            ModBlocks.DEFENSIVE_ARRAY.get(),
                            ModBlocks.TRAPPING_ARRAY.get(),
                            ModBlocks.TELEPORTATION_ARRAY.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<FormationFlagBlock.FormationFlagBlockEntity>> FORMATION_FLAG =
            BLOCK_ENTITIES.register("formation_flag",
                    () -> BlockEntityType.Builder.of(FormationFlagBlock.FormationFlagBlockEntity::new,
                            ModBlocks.FORMATION_FLAG.get(),
                            ModBlocks.SPIRIT_GATHERING_FLAG.get())
                            .build(null));

    public static final RegistryObject<BlockEntityType<CultivationChamberBlock.CultivationChamberBlockEntity>> CULTIVATION_CHAMBER =
            BLOCK_ENTITIES.register("cultivation_chamber",
                    () -> BlockEntityType.Builder.of(CultivationChamberBlock.CultivationChamberBlockEntity::new,
                            ModBlocks.CULTIVATION_CHAMBER.get())
                            .build(null));
}