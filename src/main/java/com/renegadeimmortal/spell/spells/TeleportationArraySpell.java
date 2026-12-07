package com.renegadeimmortal.spell.spells;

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

public class TeleportationArraySpell extends Spell {
    public TeleportationArraySpell() {
        super(new Builder("teleportation_array", "Teleportation Array", "Teleportation Array", SpellCategory.FORMATION)
                .minRealmTier(5)
                .baseQiCost(5000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("teleportation_array_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            BlockPos pos = player.blockPosition().above(2);

            serverLevel.setBlock(pos, com.renegadeimmortal.init.ModBlocks.TELEPORTATION_ARRAY.get().defaultBlockState(), 3);

            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 100, 3, 3, 3, 0.1);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 50, 3, 3, 3, 0.05);
            serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 3.0f, 0.8f);

            // Link to player's home position if not set
            if (player.getPersistentData().getLong("home_x") == 0) {
                player.getPersistentData().putLong("home_x", (long) player.getX());
                player.getPersistentData().putLong("home_y", (long) player.getY());
                player.getPersistentData().putLong("home_z", (long) player.getZ());
            }
        }
    }

    @Override
    protected void onCast(Player player, net.minecraft.world.entity.LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            long homeX = player.getPersistentData().getLong("home_x");
            long homeY = player.getPersistentData().getLong("home_y");
            long homeZ = player.getPersistentData().getLong("home_z");

            if (homeX != 0) {
                player.teleportTo(homeX, homeY, homeZ);
                serverLevel.sendParticles(ParticleTypes.END_ROD, homeX, homeY, homeZ, 50, 2, 2, 2, 0.1);
                serverLevel.playSound(null, homeX, homeY, homeZ, SoundEvents.END_PORTAL_SPAWN, SoundSource.PLAYERS, 2.0f, 1.0f);
            }
        }
    }
}