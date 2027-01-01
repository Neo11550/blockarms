package com.blockarms.mixin;

import com.blockarms.ModEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Mob;

/** A knocked-out or flashbanged mob does no thinking: no walking, no attacking. */
@Mixin(Mob.class)
public abstract class KnockedOutMobMixin {
	@Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
	private void blockarms$noAi(CallbackInfo ci) {
		Mob mob = (Mob) (Object) this;

		if (mob.hasEffect(ModEffects.KNOCKED_OUT) || mob.hasEffect(ModEffects.FLASHED)) {
			ci.cancel();
		}
	}
}
