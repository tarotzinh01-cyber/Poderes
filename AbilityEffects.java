package com.elementalmastery.ability;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Efeitos no servidor. Cada método devolve false se nada aconteceu (não gasta recarga). */
public final class AbilityEffects {
    private static final double RANGE = 24;

    private AbilityEffects() {}

    public static boolean cast(ServerPlayer player, Ability ability) {
        ServerLevel level = player.serverLevel();
        return switch (ability) {
            case FROST_BURST -> area(player, player.position(), 6, ParticleTypes.SNOWFLAKE, target -> {
                freeze(target, 100, 3);
            });
            case ICE_LANCE -> iceLance(player);
            case BLIZZARD -> area(player, player.position(), 12, ParticleTypes.SNOWFLAKE, target -> {
                hurt(player, target, 10);
                freeze(target, 200, 4);
            });
            case FIREBALL -> fireball(player);
            case FLAME_WAVE -> area(player, player.position(), 7, ParticleTypes.FLAME, target -> {
                hurt(player, target, 6);
                target.setSecondsOnFire(6);
            });
            case ERUPTION -> area(player, aimPoint(player), 6, ParticleTypes.LAVA, target -> {
                hurt(player, target, 18);
                target.setSecondsOnFire(8);
                target.setDeltaMovement(target.getDeltaMovement().add(0, 0.8, 0));
                target.hurtMarked = true;
            });
            case LIGHTNING_STRIKE -> strikeAim(player);
            case THUNDER_DASH -> dash(player);
            case STORM -> storm(player);
            case HEAL -> heal(player);
            case ROOTS -> area(player, player.position(), 8, ParticleTypes.COMPOSTER, target -> {
                hurt(player, target, 4);
                effect(target, MobEffects.MOVEMENT_SLOWDOWN, 120, 6);
            });
            case BLESSING -> blessing(player);
            case BLINK -> blink(player);
            case VOID_PULL -> area(player, player.position(), 10, ParticleTypes.PORTAL, target -> {
                Vec3 pull = player.position().subtract(target.position()).normalize().scale(1.2);
                target.setDeltaMovement(pull.x, 0.4, pull.z);
                target.hurtMarked = true;
                hurt(player, target, 5);
            });
            case COLLAPSE -> area(player, aimPoint(player), 7, ParticleTypes.REVERSE_PORTAL, target -> {
                hurt(player, target, 18);
                effect(target, MobEffects.WITHER, 100, 1);
                effect(target, MobEffects.WEAKNESS, 160, 1);
            });
        };
    }

    // ---- poderes individuais ----

    private static boolean fireball(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        SmallFireball ball = new SmallFireball(player.level(), player, look.x, look.y, look.z);
        ball.setPos(player.getX() + look.x, player.getEyeY() - 0.1 + look.y, player.getZ() + look.z);
        player.level().addFreshEntity(ball);
        sound(player, SoundEvents.BLAZE_SHOOT);
        return true;
    }

    private static boolean iceLance(ServerPlayer player) {
        LivingEntity target = aimedEntity(player);
        Vec3 start = player.getEyePosition();
        Vec3 end = target != null ? target.getBoundingBox().getCenter() : aimPoint(player);
        for (int i = 1; i <= 20; i++) {
            Vec3 point = start.lerp(end, i / 20.0);
            particles(player.serverLevel(), ParticleTypes.SNOWFLAKE, point, 3, 0.05);
        }
        sound(player, SoundEvents.GLASS_BREAK);
        if (target != null) {
            hurt(player, target, 10);
            freeze(target, 120, 3);
        }
        return true;
    }

    private static boolean strikeAim(ServerPlayer player) {
        LivingEntity target = aimedEntity(player);
        bolt(player.serverLevel(), target != null ? target.position() : aimPoint(player));
        if (target != null) {
            hurt(player, target, 10);
        }
        return true;
    }

    private static boolean dash(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        player.setDeltaMovement(look.x * 1.8, Math.max(0.3, look.y * 1.2), look.z * 1.8);
        player.hurtMarked = true;
        effect(player, MobEffects.MOVEMENT_SPEED, 100, 2);
        particles(player.serverLevel(), ParticleTypes.ELECTRIC_SPARK, player.position().add(0, 1, 0), 40, 0.5);
        sound(player, SoundEvents.TRIDENT_RIPTIDE_1);
        return true;
    }

    private static boolean storm(ServerPlayer player) {
        List<LivingEntity> targets = targets(player, player.position(), 14);
        if (targets.isEmpty()) {
            return false;
        }
        targets.stream().limit(8).forEach(target -> {
            bolt(player.serverLevel(), target.position());
            hurt(player, target, 16);
        });
        return true;
    }

    private static boolean heal(ServerPlayer player) {
        if (player.getHealth() >= player.getMaxHealth()) {
            return false;
        }
        player.heal(8);
        particles(player.serverLevel(), ParticleTypes.HEART, player.position().add(0, 1.5, 0), 10, 0.4);
        sound(player, SoundEvents.AMETHYST_BLOCK_CHIME);
        return true;
    }

    private static boolean blessing(ServerPlayer player) {
        List<ServerPlayer> friends = player.serverLevel().getEntitiesOfClass(ServerPlayer.class,
                player.getBoundingBox().inflate(10), other -> other.isAlive() && !other.isSpectator());
        for (ServerPlayer friend : friends) {
            friend.heal(10);
            effect(friend, MobEffects.REGENERATION, 200, 1);
            particles(player.serverLevel(), ParticleTypes.HAPPY_VILLAGER, friend.position().add(0, 1, 0), 30, 0.6);
        }
        sound(player, SoundEvents.BEACON_ACTIVATE);
        return true;
    }

    private static boolean blink(ServerPlayer player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        double max = player.pick(8, 1, false).getLocation().distanceTo(eye);
        // Recua a partir do ponto mirado até achar espaço livre, para não entrar em paredes.
        for (double distance = max; distance >= 1; distance -= 0.5) {
            Vec3 destination = eye.add(look.scale(distance)).subtract(0, player.getEyeHeight(), 0);
            AABB box = player.getBoundingBox().move(destination.subtract(player.position()));
            if (player.level().noCollision(player, box)
                    && player.level().getWorldBorder().isWithinBounds(BlockPos.containing(destination))) {
                particles(player.serverLevel(), ParticleTypes.PORTAL, player.position().add(0, 1, 0), 30, 0.4);
                player.stopRiding();
                player.teleportTo(destination.x, destination.y, destination.z);
                player.resetFallDistance();
                sound(player, SoundEvents.ENDERMAN_TELEPORT);
                return true;
            }
        }
        return false;
    }

    // ---- utilitários ----

    private interface TargetAction {
        void apply(LivingEntity target);
    }

    private static boolean area(ServerPlayer player, Vec3 center, double radius,
                                ParticleOptions particle, TargetAction action) {
        List<LivingEntity> targets = targets(player, center, radius);
        particles(player.serverLevel(), particle, center.add(0, 1, 0), (int) (radius * 25), radius / 3);
        sound(player, SoundEvents.EVOKER_CAST_SPELL);
        targets.forEach(action::apply);
        return true;
    }

    /** Alvos de área: hostis, jogadores (se o PvP permitir) e criaturas que estejam a atacar. */
    private static List<LivingEntity> targets(ServerPlayer player, Vec3 center, double radius) {
        AABB box = AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
        return player.serverLevel().getEntitiesOfClass(LivingEntity.class, box, target ->
                canHarm(player, target)
                        && (target instanceof Enemy || target instanceof Player
                        || (target instanceof Mob mob && mob.getTarget() == player))
                        && target.position().distanceToSqr(center) <= radius * radius);
    }

    private static boolean canHarm(ServerPlayer player, Entity target) {
        if (!(target instanceof LivingEntity) || target == player || !target.isAlive()
                || target instanceof ArmorStand || target.isSpectator() || player.isAlliedTo(target)) {
            return false;
        }
        if (target instanceof OwnableEntity pet && player.getUUID().equals(pet.getOwnerUUID())) {
            return false;
        }
        return !(target instanceof Player other) || (!other.isCreative() && player.canHarmPlayer(other));
    }

    private static Vec3 aimPoint(ServerPlayer player) {
        LivingEntity target = aimedEntity(player);
        return target != null ? target.position() : player.pick(RANGE, 1, false).getLocation();
    }

    private static LivingEntity aimedEntity(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        HitResult block = player.pick(RANGE, 1, false);
        Vec3 end = block.getLocation();
        AABB box = player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, start, end, box,
                entity -> canHarm(player, entity), start.distanceToSqr(end));
        return hit != null && hit.getEntity() instanceof LivingEntity living ? living : null;
    }

    private static void hurt(ServerPlayer player, LivingEntity target, float amount) {
        target.hurt(player.damageSources().indirectMagic(player, player), amount);
    }

    private static void freeze(LivingEntity target, int ticks, int slowness) {
        effect(target, MobEffects.MOVEMENT_SLOWDOWN, ticks, slowness);
        target.setTicksFrozen(target.getTicksRequiredToFreeze() + ticks);
    }

    private static void effect(LivingEntity target, MobEffect effect, int ticks, int amplifier) {
        target.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    /** Raio apenas visual: não incendeia nada e o dano fica creditado ao jogador. */
    private static void bolt(ServerLevel level, Vec3 position) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(position);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
    }

    private static void particles(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread) {
        level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread / 2, spread, 0.02);
    }

    private static void sound(ServerPlayer player, SoundEvent sound) {
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1, 1);
    }
}
