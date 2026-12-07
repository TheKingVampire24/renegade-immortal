package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.block.SpiritGatheringArrayBlock;
import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class SpiritGatheringArraySpell extends Spell {
    public SpiritGatheringArraySpell() {
        super(new Builder("spirit_gathering_array", "Spirit Gathering Array", "Spirit Gathering Array", SpellCategory.FORMATION)
                .minRealmTier(2)
                .baseQiCost(500)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.RARE)
                .animationName("spirit_gathering_array_cast")
                .castTimeSeconds(2.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            BlockPos pos = player.blockPosition().above(2);

            serverLevel.setBlock(pos, com.renegadeimmortal.init.ModBlocks.SPIRIT_GATHERING_ARRAY.get().defaultBlockState(), 3);

            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 50, 2, 2, 2, 0.1);
            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 30, 2, 2, 2, 0.05);
            serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 2.0f, 1.0f);
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        onCast(player, level);
    }
}