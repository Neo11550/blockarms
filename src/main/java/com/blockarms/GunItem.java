package com.blockarms;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Right-click: shoot (hold for automatic guns). Sneak + right-click: reload.
 * Bullets are instant ray traces, so no projectile entities are needed.
 */
public class GunItem extends Item {
	private final GunSpec spec;

	public GunItem(Properties properties, GunSpec spec) {
		super(properties);
		this.spec = spec;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (player.isShiftKeyDown() || loaded(stack) <= 0) {
			if (level instanceof ServerLevel serverLevel) {
				reload(serverLevel, player, stack);
			}

			return InteractionResult.CONSUME;
		}

		// Semi-automatic guns also count as "in use" so holding the button does not repeat.
		player.startUsingItem(hand);

		if (level instanceof ServerLevel serverLevel) {
			shoot(serverLevel, player, stack);
		}

		return InteractionResult.CONSUME;
	}

	@Override
	public void onUseTick(Level level, LivingEntity user, ItemStack stack, int ticksRemaining) {
		if (!this.spec.auto() || !(level instanceof ServerLevel serverLevel) || !(user instanceof Player player)) {
			return;
		}

		int heldTicks = getUseDuration(stack, user) - ticksRemaining;

		if (heldTicks <= 0 || heldTicks % this.spec.interval() != 0) {
			return;
		}

		if (loaded(stack) <= 0) {
			player.stopUsingItem();
			reload(serverLevel, player, stack);
			return;
		}

		shoot(serverLevel, player, stack);
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	private void shoot(ServerLevel level, Player player, ItemStack stack) {
		stack.set(ModItems.LOADED, loaded(stack) - 1);
		player.getCooldowns().addCooldown(stack, this.spec.interval());
		play(level, player, this.spec.sound(), 1.6F, 0.95F + level.getRandom().nextFloat() * 0.1F);

		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F);
		Vec3 muzzle = eye.add(look.scale(1.2)).add(0, -0.15, 0);
		level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 2, 0.02, 0.02, 0.02, 0.01);

		// Add up pellet damage so a shotgun hits once with the total.
		Map<LivingEntity, Float> hits = new HashMap<>();

		for (int i = 0; i < this.spec.pellets(); i++) {
			traceBullet(level, player, eye, spread(level, look), hits);
		}

		if (hits.isEmpty()) {
			return;
		}

		DamageSource source = new DamageSource(
				level.registryAccess()
						.lookupOrThrow(Registries.DAMAGE_TYPE)
						.get(BlockArms.id("bullet")).orElseThrow(),
				player);
		hits.forEach((target, damage) -> target.hurtServer(level, source, damage));
	}

	private void traceBullet(ServerLevel level, Player player, Vec3 from, Vec3 direction, Map<LivingEntity, Float> hits) {
		Vec3 to = from.add(direction.scale(this.spec.range()));
		BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		boolean hitBlock = block.getType() != HitResult.Type.MISS;

		if (hitBlock) {
			to = block.getLocation();
		}

		LivingEntity closest = null;
		Vec3 closestPoint = null;
		double closestDistance = Double.MAX_VALUE;
		AABB path = new AABB(from, to).inflate(1.0);

		for (Entity entity : level.getEntities(player, path, e -> e instanceof LivingEntity && e.isAlive() && e.isPickable())) {
			AABB box = entity.getBoundingBox().inflate(0.1);
			Optional<Vec3> point = box.contains(from) ? Optional.of(from) : box.clip(from, to);

			if (point.isPresent() && from.distanceToSqr(point.get()) < closestDistance) {
				closest = (LivingEntity) entity;
				closestPoint = point.get();
				closestDistance = from.distanceToSqr(closestPoint);
			}
		}

		if (closest != null) {
			hits.merge(closest, this.spec.damage(), Float::sum);
			level.sendParticles(ParticleTypes.CRIT, closestPoint.x, closestPoint.y, closestPoint.z, 4, 0.1, 0.1, 0.1, 0.1);
		} else if (hitBlock) {
			level.sendParticles(ParticleTypes.SMOKE, to.x, to.y, to.z, 3, 0.03, 0.03, 0.03, 0.01);
		}
	}

	private Vec3 spread(ServerLevel level, Vec3 look) {
		double amount = Math.tan(Math.toRadians(this.spec.spread()));
		return look.add(
				level.getRandom().nextGaussian() * amount * 0.5,
				level.getRandom().nextGaussian() * amount * 0.5,
				level.getRandom().nextGaussian() * amount * 0.5).normalize();
	}

	private void reload(ServerLevel level, Player player, ItemStack stack) {
		int missing = this.spec.magazine() - loaded(stack);

		if (missing <= 0) {
			return;
		}

		int added = player.hasInfiniteMaterials() ? missing : takeAmmo(player, missing);

		if (added == 0) {
			play(level, player, ModSounds.EMPTY, 1.0F, 1.0F);
			player.getCooldowns().addCooldown(stack, 10);
			player.sendOverlayMessage(Component.translatable("message.blockarms.no_ammo",
					Component.translatable(this.spec.ammo().item().getDescriptionId())));
			return;
		}

		stack.set(ModItems.LOADED, loaded(stack) + added);
		player.getCooldowns().addCooldown(stack, this.spec.reload());
		play(level, player, ModSounds.RELOAD, 1.0F, 1.0F);
	}

	private int takeAmmo(Player player, int wanted) {
		Item ammo = this.spec.ammo().item();
		Inventory inventory = player.getInventory();
		int taken = 0;

		for (int slot = 0; slot < inventory.getContainerSize() && taken < wanted; slot++) {
			ItemStack candidate = inventory.getItem(slot);

			if (candidate.getItem() == ammo) {
				int amount = Math.min(wanted - taken, candidate.getCount());
				candidate.shrink(amount);
				taken += amount;
			}
		}

		return taken;
	}

	private static void play(ServerLevel level, Player player, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	private static int loaded(ItemStack stack) {
		return stack.getOrDefault(ModItems.LOADED, 0);
	}

	// Keeps the gun from bobbing every time the ammo count changes.
	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	// The bar under the icon shows the rounds left.
	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F * loaded(stack) / this.spec.magazine());
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return 0xF2C230;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable("tooltip.blockarms.ammo", loaded(stack), this.spec.magazine(),
				Component.translatable(this.spec.ammo().item().getDescriptionId())).withStyle(ChatFormatting.GOLD));
		lines.accept(Component.translatable(this.spec.auto() ? "tooltip.blockarms.auto" : "tooltip.blockarms.semi").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable("tooltip.blockarms.reload").withStyle(ChatFormatting.DARK_GRAY));
	}
}
