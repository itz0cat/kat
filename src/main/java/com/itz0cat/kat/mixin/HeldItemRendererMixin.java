package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.combat.LowFireShieldTweakModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
	@Inject(
		method = "renderFirstPersonItem",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER)
	)
	private void kat$offsetShield(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
								  float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
								  OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
		if (!item.isOf(Items.SHIELD)) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		LowFireShieldTweakModule mod = kat.getModuleManager().get(LowFireShieldTweakModule.class);
		if (mod != null && mod.isEnabled()) {
			matrices.translate(0.0f, mod.getShieldOffsetY(), 0.0f);
		}
	}
}
