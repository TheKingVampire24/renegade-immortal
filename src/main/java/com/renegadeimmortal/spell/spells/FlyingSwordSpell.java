package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.entity.FlyingSwordEntity;
import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class FlyingSwordSpell extends Spell {
    public FlyingSwordSpell() {
        super(new Builder("flying_sword", "Flying Sword", "Flying Sword", SpellCategory.SWORD)
                .minRealmTier(3)
                .baseQiCost(1000)
                .baseCooldownTicks(400)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("flying_sword_cast")
                .castTimeSeconds(1.5f)
                .requiresTarget(false));
    }

    @Override
    protected void onCast(Player player, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.getEyePosition();
            Vec3 look = player.getLookAngle();

            FlyingSwordEntity sword = new FlyingSwordEntity(serverLevel, player, level);
            sword.setPos(pos.x, pos.y, pos.z);
            sword.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 2.0f + level * 0.2f, 1.0f);

            serverLevel.addFreshEntity(sword);

            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }

    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            FlyingSwordEntity sword = new FlyingSwordEntity(serverLevel, player, level);
            sword.setPos(player.getEyePosition());
            sword.setTarget(target);

            serverLevel.addFreshEntity(sword);

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 2.0f, 1.5f);
        }
    }
}