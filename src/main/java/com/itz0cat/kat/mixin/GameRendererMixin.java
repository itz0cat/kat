package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.movement.NoHurtCamModule;
import com.itz0cat.kat.module.movement.NoViewBobModule;
import com.itz0cat.kat.module.movement.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void kat$modifyFov(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ZoomModule zoom = kat.getModuleManager().get(ZoomModule.class);
		if (zoom != null) {
			cir.setReturnValue(zoom.applyFov(cir.getReturnValueF()));
		}
	}

	@Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
	private void kat$cancelHurtCam(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		NoHurtCamModule mod = kat.getModuleManager().get(NoHurtCamModule.class);
		if (mod != null && mod.isEnabled()) {
			ci.cancel();
		}
	}

	@Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
	private void kat$cancelViewBob(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		NoViewBobModule mod = kat.getModuleManager().get(NoViewBobModule.class);
		if (mod != null && mod.isEnabled()) {
			ci.cancel();
		}
	}
}
