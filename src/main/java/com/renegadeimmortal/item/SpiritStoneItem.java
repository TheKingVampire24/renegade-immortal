package com.renegadeimmortal.item;

import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class SpiritStoneItem extends Item {
    private final int qiValue;

    public SpiritStoneItem(Properties properties, int qiValue) {
        super(properties);
        this.qiValue = qiValue;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            CultivationUtil.addQi(player, qiValue);
            player.sendSystemMessage(Component.translatable("item.renegadeimmortal.spirit_stone.absorbed", qiValue)
                    .withStyle(ChatFormatting.GREEN));

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.renegadeimmortal.spirit_stone.tooltip", qiValue)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.renegadeimmortal.spirit_stone.use").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    public int getQiValue() {
        return qiValue;
    }
}