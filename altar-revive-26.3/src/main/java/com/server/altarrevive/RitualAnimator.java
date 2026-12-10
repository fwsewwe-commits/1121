package com.server.altarrevive;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public class RitualAnimator {

    private static class ActiveDescent {
        final UUID playerUuid;
        final ServerLevel level;
        final Vec3 targetCenter;
        int ticksRemaining;

        ActiveDescent(UUID playerUuid, ServerLevel level, Vec3 targetCenter, int durationTicks) {
            this.playerUuid = playerUuid;
            this.level = level;
            this.targetCenter = targetCenter;
            this.ticksRemaining = durationTicks;
        }
    }

    private static final List<ActiveDescent> ACTIVE_DESCENTS = new CopyOnWriteArrayList<>();

    public static void startReviveRitual(
            MinecraftServer server,
            ServerLevel level,
            ServerPlayer initiator,
            ServerPlayer target,
            BlockPos beaconPos,
            List<BlockPos> firePositions
    ) {
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§6§l[Ритуал] §e" + initiator.getName().getString()
                        + " §fначал воскрешение §b" + target.getName().getString() + "§f!"),
                false
        );

        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
        if (lightning != null) {
            lightning.moveTo(Vec3.atBottomCenterOf(beaconPos.above()));
            lightning.setVisualOnly(true);
            level.addFreshEntity(lightning);
        }

        for (BlockPos firePos : firePositions) {
            if (level.getBlockState(firePos).is(Blocks.FIRE) || level.getBlockState(firePos).is(Blocks.SOUL_FIRE)) {
                level.setBlockAndUpdate(firePos, Blocks.AIR.defaultBlockState());
                level.sendParticles(ParticleTypes.LARGE_SMOKE,
                        firePos.getX() + 0.5, firePos.getY() + 0.3, firePos.getZ() + 0.5,
                        12, 0.25, 0.2, 0.25, 0.02);
            }
        }
        level.playSound(null, beaconPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.2f, 0.9f);
        level.playSound(null, beaconPos, SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.0f);

        double cx = beaconPos.getX() + 0.5;
        double cz = beaconPos.getZ() + 0.5;
        double spawnY = beaconPos.getY() + 10.0;

        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, beaconPos.getY() + 1.5, cz, 80, 0.6, 1.0, 0.6, 0.35);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, cx, spawnY, cz, 50, 0.5, 0.5, 0.5, 0.08);

        target.setGameMode(GameType.SURVIVAL);
        target.teleportTo(level, cx, spawnY, cz, java.util.Set.of(), target.getYRot(), target.getXRot(), false);
        target.setDeltaMovement(Vec3.ZERO);
        target.fallDistance = 0.0f;

        target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 140, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 120, 4, false, false, false));

        ACTIVE_DESCENTS.add(new ActiveDescent(target.getUUID(), level, new Vec3(cx, beaconPos.getY() + 1.0, cz), 100));
    }

    public static void onServerTick(MinecraftServer server) {
        if (ACTIVE_DESCENTS.isEmpty()) return;

        for (ActiveDescent descent : ACTIVE_DESCENTS) {
            ServerPlayer player = server.getPlayerList().getPlayer(descent.playerUuid);
            if (player == null || !player.isAlive() || descent.ticksRemaining <= 0) {
                ACTIVE_DESCENTS.remove(descent);
                continue;
            }

            Vec3 pos = player.position();
            double dx = (descent.targetCenter.x - pos.x) * 0.12;
            double dz = (descent.targetCenter.z - pos.z) * 0.12;
            double vy = Math.max(player.getDeltaMovement().y, -0.14);
            player.setDeltaMovement(dx, vy, dz);
            player.hurtMarked = true;
            player.fallDistance = 0.0f;

            double angle = (100 - descent.ticksRemaining) * 0.45;
            double radius = 0.75;
            double px = pos.x + Math.cos(angle) * radius;
            double pz = pos.z + Math.sin(angle) * radius;

            descent.level.sendParticles(ParticleTypes.END_ROD, px, pos.y + 0.9, pz, 2, 0.05, 0.1, 0.05, 0.01);
            descent.level.sendParticles(ParticleTypes.SOUL, pos.x, pos.y + 0.2, pos.z, 2, 0.25, 0.1, 0.25, 0.02);
            descent.level.sendParticles(ParticleTypes.ENCHANT, pos.x, pos.y + 1.2, pos.z, 4, 0.4, 0.5, 0.4, 0.05);

            if (player.onGround() && descent.ticksRemaining < 85) {
                descent.level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.x, pos.y + 0.5, pos.z, 45, 0.5, 0.3, 0.5, 0.25);
                descent.level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 1.2f);
                ACTIVE_DESCENTS.remove(descent);
                continue;
            }

            descent.ticksRemaining--;
            if (descent.ticksRemaining <= 0) {
                ACTIVE_DESCENTS.remove(descent);
            }
        }
    }
}
