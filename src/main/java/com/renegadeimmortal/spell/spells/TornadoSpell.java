package com.renegadeimmortal.spell.spells;

import com.renegadeimmortal.spell.Spell;
import com.renegadeimmortal.spell.SpellCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TornadoSpell extends Spell {
    public TornadoSpell() {
        super(new Builder("tornado", "Tornado", "Tornado", SpellCategory.WIND)
                .minRealmTier(4)
                .baseQiCost(2000)
                .baseCooldownTicks(1200)
                .maxLevel(10)
                .rarity(net.minecraft.world.item.Rarity.EPIC)
                .animationName("tornado_cast")
                .castTimeSeconds(3.0f)
                .requiresTarget(true));
    }

    @Override
    protected void onCast(Player player, int level) {
    }


    @Override
    protected void onCast(Player player, LivingEntity target, int level) {
        if (player.level() instanceof ServerLevel serverLevel) {
            Vec3 pos = player.getLookAngle().scale(10).add(player.position());
            serverLevel.setBlock(BlockPos.containing(pos), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 3.0f, 0.8f);

            for (int y = 0; y < 20; y++) {
                double radius = 4.0 + (y / 20.0) * 6.0;
                for (int i = 0; i < 16; i++) {
                    double angle = (i / 16.0) * Math.PI * 2;
                    double x = pos.x + Math.cos(angle) * radius;
                    double z = pos.z + Math.sin(angle) * radius;
                    serverLevel.sendParticles(ParticleTypes.CLOUD, x, pos.y + y, z, 10, 0.5, 0.5, 0.5, 0.1);
                }
            }

            serverLevel.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 3.0f, 0.8f);

            AABB box = new AABB(pos.x - 8, pos.y - 8, pos.z - 8, pos.x + 8, pos.y + 20, pos.z + 8);
            List<Entity> entities = serverLevel.getEntitiesOfClass(Entity.class, box, e -> e != target);

            for (Entity entity : entities) {
                Vec3 toCenter = pos.subtract(entity.position());
                double dist = toCenter.length();
                if (dist < 8 && dist > 0) {
                    Vec3 force = toCenter.normalize().scale(1.0 / dist * (level + 1) * 0.5);
                    entity.push(force.x, 0.5, force.z);
                    if (entity instanceof LivingEntity living) {
                        living.hurt(serverLevel.damageSources().magic(), (float) (6.0 + level * 1.5));
                    }
                }
            }
        }
    }
}