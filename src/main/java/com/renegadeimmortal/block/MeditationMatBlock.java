package com.renegadeimmortal.block;

import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MeditationMatBlock extends HorizontalDirectionalBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 2, 16);

    public MeditationMatBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            var dataOpt = CultivationUtil.getCultivationData(serverPlayer);
            if (dataOpt.isPresent()) {
                var data = dataOpt.get();
                if (!data.isInMeditation()) {
                    data.setMeditation(true);
                    com.renegadeimmortal.network.PacketHandler.sendToPlayer(serverPlayer,
                            new com.renegadeimmortal.network.packets.CultivationEffectPacket(
                                    3, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5,
                                    data.getRealm().tier, data.getStage().number
                            ));
                    serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable("block.renegadeimmortal.meditation_mat.started")
                            .withStyle(net.minecraft.ChatFormatting.GREEN));
                } else {
                    data.setMeditation(false);
                    com.renegadeimmortal.network.PacketHandler.sendToPlayer(serverPlayer,
                            new com.renegadeimmortal.network.packets.CultivationEffectPacket(
                                    4, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5,
                                    data.getRealm().tier, data.getStage().number
                            ));
                    serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable("block.renegadeimmortal.meditation_mat.stopped")
                            .withStyle(net.minecraft.ChatFormatting.YELLOW));
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!level.isClientSide()) {
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}