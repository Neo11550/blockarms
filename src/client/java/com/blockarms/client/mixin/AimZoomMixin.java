package com.blockarms.client.mixin;

import com.blockarms.GunItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.player.AbstractClientPlayer;

/** Zooms the view while aiming a gun. */
@Mixin(AbstractClientPlayer.class)
public abstract class AimZoomMixin {
	@Inject(method = "getFieldOfViewModifier", at = @At("RETURN"), cancellable = true)
	private void blockarms$zoom(CallbackInfoReturnable<Float> cir) {
		AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;

		if (player.isUsingItem() && player.getUseItem().getItem() instanceof GunItem gun) {
			cir.setReturnValue(cir.getReturnValueF() * gun.zoom());
		}
	}
}
