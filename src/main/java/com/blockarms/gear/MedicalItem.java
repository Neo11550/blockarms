package com.blockarms.gear;

import java.util.function.Consumer;

import com.blockarms.ModEffects;
import com.blockarms.ModSounds;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

/** A bandage stops bleeding; a first aid kit also sorts out wounded limbs and heals. */
public class MedicalItem extends Item {
	private final boolean kit;

	public MedicalItem(Properties properties, boolean kit) {
		super(properties);
		this.kit = kit;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		boolean hurt = player.getHealth() < player.getMaxHealth() || player.hasEffect(ModEffects.BLEEDING)
				|| this.kit && player.hasEffect(ModEffects.ARM_WOUND);

		if (!hurt) {
			return InteractionResult.PASS;
		}

		player.startUsingItem(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.ATTACH, SoundSource.PLAYERS, 0.7F, 1.3F);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return this.kit ? 48 : 28;
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity user) {
		if (!level.isClientSide()) {
			user.removeEffect(ModEffects.BLEEDING);

			if (this.kit) {
				user.removeEffect(ModEffects.ARM_WOUND);
				user.removeEffect(MobEffects.SLOWNESS);
				user.removeEffect(MobEffects.WEAKNESS);
				user.heal(10.0F);
				user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
			} else {
				user.heal(3.0F);
			}

			if (!(user instanceof Player player && player.hasInfiniteMaterials())) {
				stack.shrink(1);
			}
		}

		return stack;
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		lines.accept(Component.translatable(this.kit ? "tooltip.blockarms.medkit" : "tooltip.blockarms.bandage").withStyle(ChatFormatting.GRAY));
	}
}
