package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.combat.LowFireShieldTweakModule;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
	@Inject(method = "renderFireOverlay", at = @At("HEAD"))
	private static void kat$lowerFireOverlay(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		LowFireShieldTweakModule mod = kat.getModuleManager().get(LowFireShieldTweakModule.class);
		if (mod != null && mod.isEnabled()) {
			matrices.translate(0.0f, mod.getFireOffsetY(), 0.0f);
		}
	}
}
