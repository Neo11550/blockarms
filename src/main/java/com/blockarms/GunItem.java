package com.blockarms;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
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

/** Left-click: shoot. Right-click (hold): aim. R: reload. */
public class GunItem extends Item {
	private static final Map<UUID, Long> NEXT_SHOT = new HashMap<>();

	private final String name;
	private final GunSpec spec;
	private final SoundEvent shotSound;
	private final SoundEvent reloadSound;

	public GunItem(Properties properties, String name, GunSpec spec) {
		super(properties);
		this.name = name;
		this.spec = spec;
		this.shotSound = ModSounds.register("shot_" + name);
		this.reloadSound = ModSounds.register("reload_" + name);
	}

	/** The Eclipse never uses up a round, so there is nothing to reload. */
	public boolean endless() {
		return this.name.equals("eclipse");
	}

	public String gunName() {
		return this.name;
	}

	public GunSpec spec() {
		return this.spec;
	}

	public SoundEvent shotSound() {
		return this.shotSound;
	}

	public SoundEvent reloadSound() {
		return this.reloadSound;
	}

	/** Right-click aims. Shooting and reloading arrive through {@link GunControls}. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND) {
			return InteractionResult.PASS;
		}

		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	/** How much the view narrows while aiming (smaller = more zoom). */
	public float zoom() {
		return this.spec.range() >= 128 ? 0.3F : this.spec.range() >= 80 ? 0.6F : 0.8F;
	}

	void pullTrigger(ServerPlayer player, ItemStack stack, boolean holding) {
		// Holding the button only repeats on automatic guns.
		if (holding && !this.spec.auto()) {
			return;
		}

		ServerLevel level = (ServerLevel) player.level();
		long now = level.getGameTime();

		if (player.hasEffect(ModEffects.KNOCKED_OUT) || GunControls.isReloading(player) || player.getCooldowns().isOnCooldown(stack) || now < NEXT_SHOT.getOrDefault(player.getUUID(), 0L)) {
			return;
		}

		if (loaded(stack) <= 0) {
			startReload(player, stack);
			return;
		}

		NEXT_SHOT.put(player.getUUID(), now + this.spec.interval());
		shoot(level, player, stack);
	}

	private void shoot(ServerLevel level, Player player, ItemStack stack) {
		if (!endless()) {
			stack.set(ModItems.LOADED, loaded(stack) - 1);
		}

		float volume = this.spec.range() >= 128 ? 3.0F : 2.0F;
		play(level, player, this.shotSound, volume, 0.96F + level.getRandom().nextFloat() * 0.08F);
		GunEvents.broadcast(player, GunEventPayload.FIRE, 0);

		boolean aiming = player.isUsingItem();
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F);
		Vec3 right = look.cross(new Vec3(0, 1, 0)).normalize();
		double side = aiming ? 0.0 : player.getMainArm() == HumanoidArm.RIGHT ? 0.22 : -0.22;
		Vec3 muzzle = eye.add(look.scale(0.5)).add(right.scale(side)).add(0, aiming ? -0.12 : -0.18, 0);

		// Do not let the bullet start on the far side of a wall.
		if (level.clip(new ClipContext(eye, muzzle, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() != HitResult.Type.MISS) {
			muzzle = eye;
		}

		// Aim the bullet at whatever is under the crosshair.
		Vec3 far = eye.add(look.scale(this.spec.range()));
		BlockHitResult block = level.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		Vec3 target = block.getType() == HitResult.Type.MISS ? far : block.getLocation();
		Vec3 aim = target;
		// A mob or player under the crosshair counts too, otherwise the bullet lands beside the spot you aimed at.
		double nearest = eye.distanceToSqr(target);

		for (Entity other : level.getEntities(player, new AABB(eye, target).inflate(1.0), e -> e.isPickable() && !e.isSpectator())) {
			Vec3 point = other.getBoundingBox().clip(eye, target).orElse(null);

			if (point != null && eye.distanceToSqr(point) < nearest) {
				nearest = eye.distanceToSqr(point);
				aim = point;
			}
		}

		// Point blank there is no room for the bullet to start off to the side.
		if (eye.distanceToSqr(aim) < 4.0) {
			muzzle = eye;
		}

		Vec3 direction = aim.subtract(muzzle).normalize();
		float spread = this.spec.spread() * (aiming ? 0.4F : 1.0F) + (player.hasEffect(ModEffects.ARM_WOUND) ? 6.0F : 0.0F);

		for (int i = 0; i < this.spec.pellets(); i++) {
			BulletEntity bullet = new BulletEntity(level, player, this.spec.damage(), this.spec.penetration(), this.spec.range());
			bullet.setPos(muzzle.x, muzzle.y, muzzle.z);
			bullet.shoot(direction.x, direction.y, direction.z, BulletEntity.SPEED, spread);
			level.addFreshEntity(bullet);
		}

		// Smoke right in front of your own eyes would block the view, so only others get it.
		for (ServerPlayer other : level.players()) {
			if (other != player) {
				level.sendParticles(other, ParticleTypes.SMOKE, false, false, muzzle.x, muzzle.y, muzzle.z, 2, 0.02, 0.02, 0.02, 0.01);
			}
		}
	}

	/** Begins a reload. The ammo goes in when the animation is over, see {@link GunControls}. */
	void startReload(ServerPlayer player, ItemStack stack) {
		if (endless() || loaded(stack) >= this.spec.magazine() || player.hasEffect(ModEffects.KNOCKED_OUT)
				|| GunControls.isReloading(player) || player.getCooldowns().isOnCooldown(stack)) {
			return;
		}

		if (!player.hasInfiniteMaterials() && Ammo.count(player, this.spec.ammo()) == 0) {
			play((ServerLevel) player.level(), player, ModSounds.EMPTY, 1.0F, 1.0F);
			player.getCooldowns().addCooldown(stack, 10);
			player.sendOverlayMessage(Component.translatable("message.blockarms.no_ammo",
					Component.translatable(this.spec.ammo().item().getDescriptionId())));
			return;
		}

		player.stopUsingItem();
		GunControls.beginReload(player, stack, this.spec.reload());
		GunEvents.broadcast(player, GunEventPayload.RELOAD, this.spec.reload());
	}

	void finishReload(ServerPlayer player, ItemStack stack) {
		int missing = this.spec.magazine() - loaded(stack);

		if (missing > 0) {
			int added = player.hasInfiniteMaterials() ? missing : Ammo.take(player, this.spec.ammo(), missing);
			stack.set(ModItems.LOADED, loaded(stack) + added);
		}
	}

	private static void play(ServerLevel level, Player player, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
	}

	public static int loaded(ItemStack stack) {
		if (stack.getItem() instanceof GunItem gun && gun.endless()) {
			return gun.spec.magazine();
		}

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
		return !endless();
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
		if (endless()) {
			lines.accept(Component.translatable("tooltip.blockarms.endless").withStyle(ChatFormatting.WHITE));
		} else {
			lines.accept(Component.translatable("tooltip.blockarms.ammo", loaded(stack), this.spec.magazine(),
					Component.translatable(this.spec.ammo().item().getDescriptionId())).withStyle(ChatFormatting.GOLD));
		}

		lines.accept(Component.translatable("tooltip.blockarms.damage",
				this.spec.pellets() > 1 ? (int) this.spec.damage() + " x " + this.spec.pellets() : String.valueOf((int) this.spec.damage()),
				Math.round(this.spec.penetration() * 100)).withStyle(ChatFormatting.RED));
		lines.accept(Component.translatable(this.spec.auto() ? "tooltip.blockarms.auto" : "tooltip.blockarms.semi").withStyle(ChatFormatting.GRAY));
		lines.accept(Component.translatable(endless() ? "tooltip.blockarms.aim_only" : "tooltip.blockarms.reload").withStyle(ChatFormatting.DARK_GRAY));
	}
}
