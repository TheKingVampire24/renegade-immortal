package com.renegadeimmortal.init;

import com.renegadeimmortal.RenegadeImmortal;
import com.renegadeimmortal.block.MeditationMatBlock;
import com.renegadeimmortal.block.SpiritGatheringArrayBlock;
import com.renegadeimmortal.block.FormationFlagBlock;
import com.renegadeimmortal.block.CultivationChamberBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RenegadeImmortal.MODID);

    // ===== MEDITATION =====
    public static final RegistryObject<Block> MEDITATION_MAT = register("meditation_mat",
            () -> new MeditationMatBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .lightLevel(state -> 5)));

    // ===== FORMATION ARRAYS =====
    public static final RegistryObject<Block> SPIRIT_GATHERING_ARRAY = register("spirit_gathering_array",
            () -> new SpiritGatheringArrayBlock(BlockBehaviour.Properties.of()
                    .strength(1.0f)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .lightLevel(state -> 10)));

    public static final RegistryObject<Block> DEFENSIVE_ARRAY = register("defensive_array",
            () -> new SpiritGatheringArrayBlock(BlockBehaviour.Properties.of()
                    .strength(2.0f)
                    .sound(SoundType.NETHERITE_BLOCK)
                    .noOcclusion()
                    .lightLevel(state -> 8)));

    public static final RegistryObject<Block> TRAPPING_ARRAY = register("trapping_array",
            () -> new SpiritGatheringArrayBlock(BlockBehaviour.Properties.of()
                    .strength(1.0f)
                    .sound(SoundType.SCULK)
                    .noOcclusion()));

    public static final RegistryObject<Block> TELEPORTATION_ARRAY = register("teleportation_array",
            () -> new SpiritGatheringArrayBlock(BlockBehaviour.Properties.of()
                    .strength(3.0f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()
                    .lightLevel(state -> 15)));

    // ===== FORMATION FLAGS =====
    public static final RegistryObject<Block> FORMATION_FLAG = register("formation_flag",
            () -> new FormationFlagBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final RegistryObject<Block> SPIRIT_GATHERING_FLAG = register("spirit_gathering_flag",
            () -> new FormationFlagBlock(BlockBehaviour.Properties.of()
                    .strength(0.5f)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> 5)));

    // ===== CULTIVATION CHAMBER =====
    public static final RegistryObject<Block> CULTIVATION_CHAMBER = register("cultivation_chamber",
            () -> new CultivationChamberBlock(BlockBehaviour.Properties.of()
                    .strength(5.0f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7)));

    public static final RegistryObject<Block> SPIRIT_STONE_BLOCK = register("spirit_stone_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(3.0f, 6.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 5)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> MID_GRADE_SPIRIT_STONE_BLOCK = register("mid_grade_spirit_stone_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(4.0f, 9.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 10)
                    .requiresCorrectToolForDrops()));

    public static final RegistryObject<Block> HIGH_GRADE_SPIRIT_STONE_BLOCK = register("high_grade_spirit_stone_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .strength(5.0f, 12.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 15)
                    .requiresCorrectToolForDrops()));

    private static RegistryObject<Block> register(String name, Supplier<Block> blockSupplier) {
        RegistryObject<Block> block = BLOCKS.register(name, blockSupplier);
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }
}
