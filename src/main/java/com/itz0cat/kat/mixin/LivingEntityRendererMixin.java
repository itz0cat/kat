package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.combat.HitColorModule;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin<S extends LivingEntityRenderState> {
	@Inject(method = "getMixColor", at = @At("RETURN"), cancellable = true)
	private void kat$customHitColor(S state, CallbackInfoReturnable<Integer> cir) {
		if (!state.hurt) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		HitColorModule mod = kat.getModuleManager().get(HitColorModule.class);
		if (mod != null && mod.isEnabled()) {
			cir.setReturnValue(mod.getMixColorArgb());
		}
	}
}
