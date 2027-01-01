package com.blockarms.mixin;

import com.blockarms.ModItems;
import com.blockarms.gear.Gear;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** A SCRAMBLE helmet strapped onto other headgear still hides your eyes from Endermen. */
@Mixin(LivingEntity.class)
abstract class GazeDisguiseMixin {
	// The body of LivingEntity.PLAYER_NOT_WEARING_DISGUISE_ITEM.
	@Inject(method = "lambda$static$0", at = @At("HEAD"), cancellable = true)
	private static void blockarms$strappedOn(LivingEntity entity, CallbackInfoReturnable<Boolean> info) {
		if (entity instanceof Player player && Gear.has(player.getItemBySlot(EquipmentSlot.HEAD), ModItems.SCRAMBLE_HELMET)) {
			info.setReturnValue(false);
		}
	}
}
