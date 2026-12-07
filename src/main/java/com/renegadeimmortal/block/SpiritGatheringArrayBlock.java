package com.renegadeimmortal.block;

import com.renegadeimmortal.init.ModBlockEntities;
import com.renegadeimmortal.init.ModItems;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;

public class SpiritGatheringArrayBlock extends Block implements EntityBlock {
    public static final IntegerProperty POWER = IntegerProperty.create("power", 0, 5);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 1, 16);

    private final int baseRadius;
    private final double qiMultiplier;

    public SpiritGatheringArrayBlock(Properties properties) {
        this(properties, 10, 2.0);
    }

    public SpiritGatheringArrayBlock(Properties properties, int baseRadius, double qiMultiplier) {
        super(properties);
        this.baseRadius = baseRadius;
        this.qiMultiplier = qiMultiplier;
        registerDefaultState(stateDefinition.any().setValue(POWER, 0).setValue(ACTIVE, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof SpiritGatheringArrayBlockEntity arrayBE) {
                ItemStack stack = player.getItemInHand(hand);

                if (isSpiritStone(stack)) {
                    if (arrayBE.insertFuel(stack)) {
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        arrayBE.setChanged();
                        level.sendBlockUpdated(pos, state, state, 3);
                        return InteractionResult.SUCCESS;
                    }
                }

                if (stack.isEmpty()) {
                    boolean newActive = !state.getValue(ACTIVE);
                    level.setBlock(pos, state.setValue(ACTIVE, newActive), 3);
                    arrayBE.setActive(newActive);
                    player.sendSystemMessage(Component.translatable(
                            newActive ? "block.renegadeimmortal.spirit_gathering_array.activated" : "block.renegadeimmortal.spirit_gathering_array.deactivated")
                            .withStyle(newActive ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.YELLOW));
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private boolean isSpiritStone(ItemStack stack) {
        return stack.is(ModItems.SPIRIT_STONE.get()) ||
                stack.is(ModItems.MID_GRADE_SPIRIT_STONE.get()) ||
                stack.is(ModItems.HIGH_GRADE_SPIRIT_STONE.get()) ||
                stack.is(ModItems.EXTREME_GRADE_SPIRIT_STONE.get());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWER, ACTIVE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpiritGatheringArrayBlockEntity(pos, state, baseRadius, qiMultiplier);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof SpiritGatheringArrayBlockEntity arrayBE) {
                arrayBE.tick();
            }
        };
    }

    public static class SpiritGatheringArrayBlockEntity extends BlockEntity {
        private final int radius;
        private final double qiMultiplier;
        private int fuel = 0;
        private int maxFuel = 1000;
        private int tickCounter = 0;

        public SpiritGatheringArrayBlockEntity(BlockPos pos, BlockState state) {
            this(pos, state, 8, 1.0);
        }

        public SpiritGatheringArrayBlockEntity(BlockPos pos, BlockState state, int radius, double qiMultiplier) {
            super(ModBlockEntities.SPIRIT_GATHERING_ARRAY.get(), pos, state);
            this.radius = radius;
            this.qiMultiplier = qiMultiplier;
        }

        public boolean insertFuel(ItemStack stack) {
            if (fuel >= maxFuel) return false;

            int qiValue = getQiValue(stack);
            if (qiValue <= 0) return false;

            fuel = Math.min(fuel + qiValue, maxFuel);
            return true;
        }

        private int getQiValue(ItemStack stack) {
            if (stack.is(ModItems.SPIRIT_STONE.get())) return 100;
            if (stack.is(ModItems.MID_GRADE_SPIRIT_STONE.get())) return 1000;
            if (stack.is(ModItems.HIGH_GRADE_SPIRIT_STONE.get())) return 10000;
            if (stack.is(ModItems.EXTREME_GRADE_SPIRIT_STONE.get())) return 100000;
            return 0;
        }

        public void setActive(boolean active) {
            if (level != null) {
                level.setBlock(worldPosition, getBlockState().setValue(ACTIVE, active), 3);
            }
        }

        public void tick() {
            if (level == null || level.isClientSide()) return;

            if (!getBlockState().getValue(ACTIVE)) return;
            if (fuel <= 0) {
                setActive(false);
                return;
            }

            tickCounter++;
            if (tickCounter >= 20) {
                tickCounter = 0;
                fuel -= 10;

                distributeQi();

                int power = (int) (5 * fuel / (double) maxFuel);
                level.setBlock(worldPosition, getBlockState().setValue(POWER, power), 3);
            }
        }

        private void distributeQi() {
            if (level instanceof ServerLevel serverLevel) {
                var players = serverLevel.getEntitiesOfClass(ServerPlayer.class,
                        new AABB(
                                worldPosition.getX() - radius, worldPosition.getY() - radius, worldPosition.getZ() - radius,
                                worldPosition.getX() + radius, worldPosition.getY() + radius, worldPosition.getZ() + radius
                        ));

                for (ServerPlayer player : players) {
                    var dataOpt = CultivationUtil.getCultivationData(player);
                    if (dataOpt.isPresent()) {
                        var data = dataOpt.get();
                        if (data.isInMeditation()) {
                            long qiGain = (long) (10 * qiMultiplier * data.getStage().getStatMultiplier() * data.getRealm().tier);
                            data.addQi(qiGain);
                        } else {
                            long qiGain = (long) (2 * qiMultiplier);
                            data.addQi(qiGain);
                        }
                    }
                }
            }
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            tag.putInt("fuel", fuel);
            tag.putInt("maxFuel", maxFuel);
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            fuel = tag.getInt("fuel");
            maxFuel = tag.getInt("maxFuel");
        }
    }
}