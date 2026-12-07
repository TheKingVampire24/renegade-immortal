package com.renegadeimmortal.block;

import com.renegadeimmortal.init.ModBlockEntities;
import com.renegadeimmortal.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public class FormationFlagBlock extends Block implements EntityBlock {
    public static final IntegerProperty FORMATION_TYPE = IntegerProperty.create("formation_type", 0, 4);
    public static final BooleanProperty CONNECTED = BooleanProperty.create("connected");
    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public FormationFlagBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FORMATION_TYPE, 0).setValue(CONNECTED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FormationFlagBlockEntity flagBE) {
                ItemStack stack = player.getItemInHand(hand);

                if (stack.isEmpty()) {
                    int newType = (state.getValue(FORMATION_TYPE) + 1) % 5;
                    level.setBlock(pos, state.setValue(FORMATION_TYPE, newType), 3);
                    flagBE.setFormationType(newType);
                    checkFormation(level, pos);
                    player.sendSystemMessage(Component.translatable(
                            "block.renegadeimmortal.formation_flag.type_" + newType)
                            .withStyle(net.minecraft.ChatFormatting.AQUA));
                    return InteractionResult.SUCCESS;
                }

                if (stack.is(ModItems.FORMATION_FLAG.get()) ||
                        stack.is(ModItems.SPIRIT_GATHERING_FLAG.get()) ||
                        stack.is(ModItems.DEFENSIVE_ARRAY_FLAG.get()) ||
                        stack.is(ModItems.TRAPPING_ARRAY_FLAG.get()) ||
                        stack.is(ModItems.TELEPORTATION_ARRAY_FLAG.get())) {
                    if (flagBE.getLinkedPos() == null) {
                        flagBE.setLinkingMode(true);
                        player.sendSystemMessage(Component.translatable(
                                "block.renegadeimmortal.formation_flag.link_start")
                                .withStyle(net.minecraft.ChatFormatting.YELLOW));
                    } else {
                        flagBE.setLinkingMode(false);
                        player.sendSystemMessage(Component.translatable(
                                "block.renegadeimmortal.formation_flag.link_cancel")
                                .withStyle(net.minecraft.ChatFormatting.GRAY));
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    public static void checkFormation(Level level, BlockPos pos) {
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMATION_TYPE, CONNECTED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FormationFlagBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, p, s, be) -> {
            if (be instanceof FormationFlagBlockEntity flagBE) {
                flagBE.tick();
            }
        };
    }

    public static class FormationFlagBlockEntity extends BlockEntity {
        private int formationType = 0;
        private BlockPos linkedPos = null;
        private boolean linkingMode = false;

        public FormationFlagBlockEntity(BlockPos pos, BlockState state) {
            super(ModBlockEntities.FORMATION_FLAG.get(), pos, state);
        }

        public void setFormationType(int type) {
            this.formationType = type;
            if (level != null) {
                level.setBlock(worldPosition, getBlockState().setValue(FORMATION_TYPE, type), 3);
            }
        }

        public int getFormationType() {
            return formationType;
        }

        public void setLinkedPos(BlockPos pos) {
            this.linkedPos = pos;
            setChanged();
        }

        public BlockPos getLinkedPos() {
            return linkedPos;
        }

        public void setLinkingMode(boolean mode) {
            this.linkingMode = mode;
        }

        public boolean isLinkingMode() {
            return linkingMode;
        }

        public void tick() {
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt("formationType", formationType);
            tag.putBoolean("linkingMode", linkingMode);
            if (linkedPos != null) {
                tag.putLong("linkedPos", linkedPos.asLong());
            }
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            formationType = tag.getInt("formationType");
            linkingMode = tag.getBoolean("linkingMode");
            if (tag.contains("linkedPos")) {
                linkedPos = BlockPos.of(tag.getLong("linkedPos"));
            }
        }
    }
}