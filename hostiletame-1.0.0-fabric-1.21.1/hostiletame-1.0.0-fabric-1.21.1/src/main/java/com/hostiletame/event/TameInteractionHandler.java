package com.hostiletame.event;

import com.hostiletame.HostileTameMod;
import com.hostiletame.api.TameMode;
import com.hostiletame.api.TameableHostile;
import com.hostiletame.config.HostileTameConfig;
import com.hostiletame.config.MobTameRule;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class TameInteractionHandler {
    private TameInteractionHandler() {
    }

    public static ActionResult onUseEntity(
            PlayerEntity player,
            World world,
            Hand hand,
            Entity entity,
            @Nullable EntityHitResult hitResult
    ) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (!(entity instanceof MobEntity mob) || !(entity instanceof TameableHostile tamed)) {
            return ActionResult.PASS;
        }

        HostileTameConfig config = HostileTameConfig.get();
        MobTameRule rule = config.getRuleFor(mob.getType());
        if (rule == null) {
            return ActionResult.PASS;
        }

        ItemStack stack = player.getStackInHand(hand);

        // 1. Wild mob taming attempt with its drop item
        if (!tamed.hostiletame$isTamed()) {
            if (!rule.matchesItem(stack)) {
                return ActionResult.PASS;
            }
            if (world.isClient) {
                return ActionResult.SUCCESS;
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            ServerWorld serverWorld = (ServerWorld) world;
            world.playSound(null, mob.getBlockPos(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.9f, 1.0f);

            if (world.random.nextFloat() < rule.tameChance) {
                tamed.hostiletame$setOwner(player.getUuid());
                tamed.hostiletame$setMode(TameMode.FOLLOW);
                mob.setPersistent();
                mob.setTarget(null);

                EntityAttributeInstance maxHealthAttr = mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
                if (maxHealthAttr != null && maxHealthAttr.getBaseValue() < rule.tamedMaxHealth) {
                    maxHealthAttr.setBaseValue(rule.tamedMaxHealth);
                    mob.setHealth(rule.tamedMaxHealth);
                } else {
                    mob.setHealth(mob.getMaxHealth());
                }

                serverWorld.spawnParticles(ParticleTypes.HEART, mob.getX(), mob.getBodyY(0.8), mob.getZ(), 7, 0.45, 0.45, 0.45, 0.02);
                world.playSound(null, mob.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.NEUTRAL, 0.8f, 1.2f);
                if (config.showActionBarFeedback) {
                    player.sendMessage(Text.translatable("message." + HostileTameMod.MOD_ID + ".tamed", mob.getDisplayName()), true);
                }
            } else {
                serverWorld.spawnParticles(ParticleTypes.SMOKE, mob.getX(), mob.getBodyY(0.8), mob.getZ(), 6, 0.35, 0.35, 0.35, 0.01);
            }
            return ActionResult.CONSUME;
        }

        // Only the owner can heal or command their tamed mob
        if (!tamed.hostiletame$isOwnedBy(player)) {
            return ActionResult.PASS;
        }

        // 2. Healing with drop item if damaged
        if (rule.matchesItem(stack) && mob.getHealth() < mob.getMaxHealth()) {
            if (world.isClient) {
                return ActionResult.SUCCESS;
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            mob.heal(rule.healAmount);
            ServerWorld serverWorld = (ServerWorld) world;
            if (config.showHeartParticlesOnHeal) {
                serverWorld.spawnParticles(ParticleTypes.HEART, mob.getX(), mob.getBodyY(0.85), mob.getZ(), 4, 0.35, 0.35, 0.35, 0.01);
            }
            world.playSound(null, mob.getBlockPos(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.85f, 1.1f);
            if (config.showActionBarFeedback) {
                player.sendMessage(
                        Text.translatable(
                                "message." + HostileTameMod.MOD_ID + ".healed",
                                mob.getDisplayName(),
                                Math.round(mob.getHealth()),
                                Math.round(mob.getMaxHealth())
                        ),
                        true
                );
            }
            return ActionResult.CONSUME;
        }

        // 3. Cycle Follow / Stay / Wander mode
        boolean sneakOk = !config.requireSneakToToggleMode || player.isSneaking();
        if (sneakOk) {
            if (world.isClient) {
                return ActionResult.SUCCESS;
            }
            TameMode nextMode = tamed.hostiletame$getMode().next();
            tamed.hostiletame$setMode(nextMode);
            mob.setTarget(null);
            mob.getNavigation().stop();

            if (config.showActionBarFeedback) {
                String key = switch (nextMode) {
                    case FOLLOW -> "message." + HostileTameMod.MOD_ID + ".mode_follow";
                    case STAY -> "message." + HostileTameMod.MOD_ID + ".mode_stay";
                    case WANDER -> "message." + HostileTameMod.MOD_ID + ".mode_wander";
                };
                player.sendMessage(Text.translatable(key, mob.getDisplayName()), true);
            }
            return ActionResult.CONSUME;
        }

        return ActionResult.PASS;
    }
}
