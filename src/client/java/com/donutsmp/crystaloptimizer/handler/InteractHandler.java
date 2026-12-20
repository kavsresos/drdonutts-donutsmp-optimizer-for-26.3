package com.donutsmp.crystaloptimizer.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Handles the client's attack on an end crystal. In 26.1+ attacks are sent as a
 * dedicated ServerboundAttackPacket (no longer part of ServerboundInteractPacket),
 * so this is called straight from the connection mixin instead of via a packet Handler.
 */
public class InteractHandler {
    private static final double MIN_EFFECTIVE_DAMAGE = 0.1;
    private static final double MAX_CRYSTAL_REACH_SQ = 25.0;
    private static final double SKIP_RAYCAST_DIST_SQ = 1.0;

    private final Minecraft client;

    public InteractHandler(Minecraft client) {
        this.client = client;
    }

    public void onAttack() {
        LocalPlayer player = this.client.player;
        if (player == null) {
            return;
        }
        if (player.getOffhandItem().getItem() instanceof EndCrystalItem) {
            return;
        }
        HitResult hitResult = this.client.hitResult;
        if (!(hitResult instanceof EntityHitResult entityHitResult)) {
            return;
        }
        Entity entity = entityHitResult.getEntity();
        if (!(entity instanceof EndCrystal crystal)) {
            return;
        }
        if (!this.isValidCrystalTarget(player, crystal)) {
            return;
        }
        if (this.canDestroyCrystal(player)) {
            this.destroyCrystal(crystal);
        }
    }

    private boolean canDestroyCrystal(LocalPlayer player) {
        MobEffectInstance weakness = player.getEffect(MobEffects.WEAKNESS);
        boolean safeDistance = this.isSafeDistanceFromCrystal(player);
        if (weakness == null && safeDistance) {
            return true;
        }
        double baseDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double weaknessPenalty = weakness != null ? 4.0 * (double) (weakness.getAmplifier() + 1) : 0.0;
        if (baseDamage > weaknessPenalty + 5.0 && safeDistance) {
            return true;
        }
        double totalDamage = this.applyCriticalAndSprintBonuses(player, this.calculateTotalDamage(player));
        double scaledDamage = this.applyAttackCooldown(player, totalDamage);
        return scaledDamage > MIN_EFFECTIVE_DAMAGE;
    }

    private double calculateTotalDamage(LocalPlayer player) {
        double baseDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        double weaponDamage = this.getWeaponDamage(player.getMainHandItem());
        MobEffectInstance strength = player.getEffect(MobEffects.STRENGTH);
        double strengthBonus = strength != null ? 3.0 * (double) (strength.getAmplifier() + 1) : 0.0;
        MobEffectInstance weakness = player.getEffect(MobEffects.WEAKNESS);
        double weaknessPenalty = weakness != null ? 4.0 * (double) (weakness.getAmplifier() + 1) : 0.0;
        return Math.max(0.0, baseDamage + weaponDamage + strengthBonus - weaknessPenalty);
    }

    private double applyAttackCooldown(LocalPlayer player, double damage) {
        float cooldown = player.getAttackStrengthScale(0.5f);
        if (cooldown >= 1.0f) {
            return damage;
        }
        if (cooldown <= 0.0f) {
            return 0.0;
        }
        return damage * (double) cooldown;
    }

    private double applyCriticalAndSprintBonuses(LocalPlayer player, double damage) {
        double result = damage;
        boolean isCritical = !player.onGround() && !player.isInWater() && !player.isPassenger() && !player.isSprinting();
        if (isCritical) {
            result *= 1.5;
        }
        if (player.isSprinting()) {
            result += 0.5;
        }
        return result;
    }

    private static Vec3 getEyePositionCompat(Entity entity) {
        AABB box = entity.getBoundingBox();
        double h = box.maxY - box.minY;
        return new Vec3((box.minX + box.maxX) * 0.5, box.minY + h * 0.9, (box.minZ + box.maxZ) * 0.5);
    }

    private static Vec3 getPositionCompat(Entity entity) {
        AABB box = entity.getBoundingBox();
        return new Vec3((box.minX + box.maxX) * 0.5, (box.minY + box.maxY) * 0.5, (box.minZ + box.maxZ) * 0.5);
    }

    private boolean isSafeDistanceFromCrystal(LocalPlayer player) {
        ClientLevel level = this.client.level;
        if (player == null || level == null) {
            return true;
        }
        Vec3 eyePos = getEyePositionCompat(player);
        double unsafeRadiusSq = 4.0;
        for (Entity entity : level.getEntities(player, player.getBoundingBox().inflate(2.0), e -> e instanceof EndCrystal)) {
            if (getPositionCompat(entity).distanceToSqr(eyePos) <= unsafeRadiusSq) {
                return false;
            }
        }
        return true;
    }

    private boolean isValidCrystalTarget(LocalPlayer player, EndCrystal crystal) {
        Vec3 eyePos = getEyePositionCompat(player);
        Vec3 targetPos = getPositionCompat(crystal);
        if (eyePos.distanceToSqr(targetPos) > MAX_CRYSTAL_REACH_SQ) {
            return false;
        }
        if (eyePos.distanceToSqr(targetPos) >= SKIP_RAYCAST_DIST_SQ) {
            ClientLevel level = this.client.level;
            if (level == null) {
                return false;
            }
            BlockHitResult clip = level.clip(new ClipContext(eyePos, targetPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (clip.getType() == HitResult.Type.BLOCK) {
                return false;
            }
        }
        return true;
    }

    private double getWeaponDamage(ItemStack item) {
        if (item.isEmpty()) {
            return 0.0;
        }
        double[] total = new double[]{0.0};
        item.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (Attributes.ATTACK_DAMAGE.equals(attribute)) {
                total[0] += modifier.amount();
            }
        });
        return total[0];
    }

    private void destroyCrystal(Entity crystal) {
        crystal.remove(Entity.RemovalReason.KILLED);
        crystal.gameEvent(GameEvent.ENTITY_DIE);
    }
}
