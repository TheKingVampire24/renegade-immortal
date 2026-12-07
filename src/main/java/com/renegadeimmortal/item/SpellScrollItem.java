package com.renegadeimmortal.item;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellRegistry;
import com.renegadeimmortal.util.CultivationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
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
import java.util.Optional;

public class SpellScrollItem extends Item {
    private final String spellId;

    public SpellScrollItem(String spellId, Properties properties) {
        super(properties);
        this.spellId = spellId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            Optional<Spell> spellOpt = SpellRegistry.getSpell(spellId);
            if (spellOpt.isPresent()) {
                Spell spell = spellOpt.get();
                int spellLevel = getSpellLevel(stack);

                if (spell.canCast(player, spellLevel)) {
                    com.renegadeimmortal.network.PacketHandler.sendToServer(
                            new com.renegadeimmortal.network.packets.SpellCastPacket(spellId, spellLevel, hand == InteractionHand.MAIN_HAND ? 0 : 1)
                    );
                    return InteractionResultHolder.sidedSuccess(stack, false);
                } else {
                    var dataOpt = CultivationUtil.getCultivationData(player);
                    if (dataOpt.isPresent()) {
                        var data = dataOpt.get();
                        if (data.getRealm().tier < spell.getRequiredRealmTier(spellLevel)) {
                            player.sendSystemMessage(Component.translatable("spell.renegadeimmortal.cannot_cast.realm")
                                    .withStyle(ChatFormatting.RED));
                        } else if (data.getCurrentQi() < spell.getQiCost(spellLevel)) {
                            player.sendSystemMessage(Component.translatable("spell.renegadeimmortal.cannot_cast.qi")
                                    .withStyle(ChatFormatting.RED));
                        } else {
                            player.sendSystemMessage(Component.translatable("spell.renegadeimmortal.cannot_cast.cooldown")
                                    .withStyle(ChatFormatting.RED));
                        }
                    }
                }
            }
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        Optional<Spell> spellOpt = SpellRegistry.getSpell(spellId);
        if (spellOpt.isPresent()) {
            Spell spell = spellOpt.get();
            int spellLevel = getSpellLevel(stack);

            tooltip.add(spell.getDisplayName());
            tooltip.add(Component.translatable("spell.renegadeimmortal.level", spellLevel).withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("spell.renegadeimmortal.qi_cost", spell.getQiCost(spellLevel)).withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("spell.renegadeimmortal.cooldown", spell.getCooldownTicks(spellLevel) / 20.0).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("spell.renegadeimmortal.required_realm", spell.getRequiredRealmTier(spellLevel)).withStyle(ChatFormatting.GOLD));
            tooltip.add(Component.translatable("spell.renegadeimmortal.category", spell.category.chineseName).withStyle(spell.category.color));
            tooltip.add(spell.getDescription());
            tooltip.add(Component.translatable("spell.renegadeimmortal.use").withStyle(ChatFormatting.DARK_GRAY));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Rarity getRarity(ItemStack stack) {
        Optional<Spell> spellOpt = SpellRegistry.getSpell(spellId);
        return spellOpt.map(s -> s.rarity).orElse(super.getRarity(stack));
    }

    public int getSpellLevel(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("spell_level")) {
            return tag.getInt("spell_level");
        }
        return 1;
    }

    public void setSpellLevel(ItemStack stack, int level) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("spell_level", Math.max(1, Math.min(level, 10)));
    }

    public String getSpellId() {
        return spellId;
    }

    public static ItemStack createScroll(String spellId, int level) {
        Optional<Spell> spellOpt = SpellRegistry.getSpell(spellId);
        if (spellOpt.isEmpty()) return ItemStack.EMPTY;

        Spell spell = spellOpt.get();
        ItemStack stack = new ItemStack(spell.getScrollItem());
        setSpellLevelStatic(stack, level);
        return stack;
    }

    private static void setSpellLevelStatic(ItemStack stack, int level) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("spell_level", Math.max(1, Math.min(level, 10)));
    }
}
