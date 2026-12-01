package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.hud.CpsModule;
import com.itz0cat.kat.module.movement.ZoomModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
	private void kat$onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ZoomModule zoom = kat.getModuleManager().get(ZoomModule.class);
		if (zoom != null && zoom.onScroll(vertical)) {
			ci.cancel();
		}
	}

	@Inject(method = "onMouseButton", at = @At("HEAD"))
	private void kat$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
		if (action != GLFW.GLFW_PRESS || client == null || client.currentScreen != null) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		CpsModule cps = kat.getModuleManager().get(CpsModule.class);
		if (cps != null && cps.isEnabled()) {
			int btn = input.button();
			if (btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
				cps.recordLeftClick();
			} else if (btn == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
				cps.recordRightClick();
			}
		}
	}
}
