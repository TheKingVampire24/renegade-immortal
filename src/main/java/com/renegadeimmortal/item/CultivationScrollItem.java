package com.renegadeimmortal.item;

import com.renegadeimmortal.cultivation.Realm;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class CultivationScrollItem extends Item {
    private final int realmTier;

    public CultivationScrollItem(int realmTier, Properties properties) {
        super(properties);
        this.realmTier = realmTier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            var dataOpt = CultivationUtil.getCultivationData(player);
            if (dataOpt.isPresent()) {
                var data = dataOpt.get();
                Realm targetRealm = Realm.fromTier(realmTier);

                if (data.getRealm().tier + 1 == realmTier) {
                    data.addComprehension(500 + realmTier * 100);
                    player.sendSystemMessage(Component.translatable("item.renegadeimmortal.cultivation_manual.studied", targetRealm.englishName)
                            .withStyle(ChatFormatting.GOLD));

                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                } else if (data.getRealm().tier >= realmTier) {
                    player.sendSystemMessage(Component.translatable("item.renegadeimmortal.cultivation_manual.already_known")
                            .withStyle(ChatFormatting.GRAY));
                } else {
                    player.sendSystemMessage(Component.translatable("item.renegadeimmortal.cultivation_manual.too_advanced")
                            .withStyle(ChatFormatting.RED));
                }
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Realm realm = Realm.fromTier(realmTier);
        tooltip.add(Component.translatable("item.renegadeimmortal.cultivation_manual.name", realm.englishName).withStyle(realm.color));
        tooltip.add(Component.translatable("item.renegadeimmortal.cultivation_manual.realm", realm.chineseName).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("item.renegadeimmortal.cultivation_manual.comprehension", 500 + realmTier * 100).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.renegadeimmortal.cultivation_manual.requirement", Realm.fromTier(realmTier - 1).englishName).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.renegadeimmortal.use").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        return switch (realmTier) {
            case 1 -> Rarity.UNCOMMON;
            case 2 -> Rarity.RARE;
            case 3, 4, 5 -> Rarity.EPIC;
            default -> Rarity.COMMON;
        };
    }
}