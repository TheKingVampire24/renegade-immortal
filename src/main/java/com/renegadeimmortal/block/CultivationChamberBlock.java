package com.renegadeimmortal.block;

import com.renegadeimmortal.init.ModBlockEntities;
import com.renegadeimmortal.init.ModMenus;
import com.renegadeimmortal.menu.CultivationChamberMenu;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class CultivationChamberBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final IntegerProperty TIER = IntegerProperty.create("tier", 1, 6);
    public static final BooleanProperty OCCUPIED = BooleanProperty.create("occupied");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 3, 15);

    public CultivationChamberBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(TIER, 1)
                .setValue(OCCUPIED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (!state.getValue(OCCUPIED)) {
                player.sendSystemMessage(Component.translatable("block.renegadeimmortal.cultivation_chamber.enter")
                        .withStyle(net.minecraft.ChatFormatting.GREEN));
                net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, new CultivationChamberMenuProvider((CultivationChamberBlockEntity) level.getBlockEntity(pos)), pos);
            } else {
                player.sendSystemMessage(Component.translatable("block.renegadeimmortal.cultivation_chamber.occupied")
                        .withStyle(net.minecraft.ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TIER, OCCUPIED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CultivationChamberBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, p, s, be) -> {
            if (be instanceof CultivationChamberBlockEntity chamberBE) {
                chamberBE.tick();
            }
        };
    }

    public static class CultivationChamberBlockEntity extends BlockEntity {
        private int tier = 1;
        private ServerPlayer occupant = null;
        private long cultivationBoost = 0;

        public CultivationChamberBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.CULTIVATION_CHAMBER.get(), pos, state);
        }

        public void setOccupant(ServerPlayer player) {
            this.occupant = player;
            cultivationBoost = calculateBoost();
            updateBlockState();
        }

        public void removeOccupant() {
            this.occupant = null;
            cultivationBoost = 0;
            updateBlockState();
        }

        private long calculateBoost() {
            return switch (tier) {
                case 1 -> 100;
                case 2 -> 500;
                case 3 -> 2000;
                case 4 -> 10000;
                case 5 -> 50000;
                case 6 -> 200000;
                default -> 0;
            };
        }

        private void updateBlockState() {
            if (level != null) {
                level.setBlock(worldPosition,
                        getBlockState()
                                .setValue(OCCUPIED, occupant != null)
                                .setValue(TIER, tier), 3);
            }
        }

        public void tick() {
            if (occupant != null && !occupant.isAlive()) {
                removeOccupant();
            }

            if (occupant != null) {
                var dataOpt = CultivationUtil.getCultivationData(occupant);
                if (dataOpt.isPresent()) {
                    var data = dataOpt.get();
                    if (data.isInMeditation()) {
                        data.addQi(cultivationBoost);
                    }
                }
            }
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt("tier", tier);
            if (occupant != null) {
                tag.putUUID("occupant", occupant.getUUID());
            }
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            tier = tag.getInt("tier");
        }
    }

    public static class CultivationChamberMenuProvider implements net.minecraft.world.MenuProvider {
        private final CultivationChamberBlockEntity chamber;

        public CultivationChamberMenuProvider(CultivationChamberBlockEntity chamber) {
            this.chamber = chamber;
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("block.renegadeimmortal.cultivation_chamber");
        }

        @Override
        public AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory playerInventory, Player player) {
            return new CultivationChamberMenu(containerId, playerInventory, chamber);
        }
    }
}