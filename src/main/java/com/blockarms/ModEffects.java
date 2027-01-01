package com.blockarms;

import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public final class ModEffects {
	public static final Holder<MobEffect> KNOCKED_OUT = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
			BlockArms.id("knocked_out"), new KnockedOut()
					.addAttributeModifier(Attributes.MOVEMENT_SPEED, BlockArms.id("knocked_out_speed"), -1.0,
							AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
					.addAttributeModifier(Attributes.JUMP_STRENGTH, BlockArms.id("knocked_out_jump"), -1.0,
							AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

	public static final Holder<MobEffect> ARM_WOUND = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
			BlockArms.id("arm_wound"), new ArmWound());

	public static final Holder<MobEffect> BLEEDING = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
			BlockArms.id("bleeding"), new Bleeding());

	/** Dazzled by a flashbang: a player sees white, a mob loses track of what it was doing. */
	public static final Holder<MobEffect> FLASHED = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
			BlockArms.id("flashed"), new Flashed());

	private static class Flashed extends MobEffect {
		Flashed() {
			super(MobEffectCategory.HARMFUL, 0xFFFFFF);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return true;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			if (entity instanceof Mob mob) {
				mob.setTarget(null);
				mob.getNavigation().stop();
			}

			return true;
		}
	}

	private static class Bleeding extends MobEffect {
		Bleeding() {
			super(MobEffectCategory.HARMFUL, 0x8A0303);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return duration % 5 == 0;
		}

		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			Blood.drip(level, entity, 1 + amplifier);
			MobEffectInstance self = entity.getEffect(BLEEDING);

			// Lose a little health every two seconds, more for repeated wounds.
			if (self != null && self.getDuration() % 40 == 0) {
				entity.hurtServer(level, new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
						.get(BlockArms.id("bleeding")).orElseThrow()), 1.0F + amplifier * 0.5F);
			}

			return true;
		}
	}

	private static class KnockedOut extends MobEffect {
		KnockedOut() {
			super(MobEffectCategory.HARMFUL, 0x202228);
		}

		@Override
		public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
			return true;
		}

		// Players are posed by PlayerPoseMixin; mobs are posed here.
		@Override
		public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
			if (entity instanceof Mob mob) {
				MobEffectInstance self = mob.getEffect(KNOCKED_OUT);
				mob.setPose(self != null && self.getDuration() <= 1 ? Pose.STANDING : Pose.SWIMMING);
			}

			return true;
		}
	}

	private static class ArmWound extends MobEffect {
		ArmWound() {
			super(MobEffectCategory.HARMFUL, 0xA01818);
		}
	}

	private static InteractionResult blockIfKnockedOut(Player player) {
		return player.hasEffect(KNOCKED_OUT) ? InteractionResult.FAIL : InteractionResult.PASS;
	}

	public static void initialize() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> blockIfKnockedOut(player));
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> blockIfKnockedOut(player));
		UseBlockCallback.EVENT.register((player, level, hand, hit) -> blockIfKnockedOut(player));
		UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> blockIfKnockedOut(player));
		UseItemCallback.EVENT.register((player, level, hand) -> blockIfKnockedOut(player));
	}
}
