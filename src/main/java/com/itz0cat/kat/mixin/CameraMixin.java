package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.movement.FreelookModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public class CameraMixin {
	@Redirect(
		method = "update",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw(F)F")
	)
	private float kat$redirectCameraYaw(Entity entity, float tickProgress) {
		KatClient kat = KatClient.getInstance();
		MinecraftClient mc = MinecraftClient.getInstance();
		if (kat != null && mc != null && entity == mc.player) {
			FreelookModule freelook = kat.getModuleManager().get(FreelookModule.class);
			if (freelook != null && freelook.isActive()) {
				return freelook.getCameraYaw();
			}
		}
		return entity.getYaw(tickProgress);
	}

	@Redirect(
		method = "update",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getPitch(F)F")
	)
	private float kat$redirectCameraPitch(Entity entity, float tickProgress) {
		KatClient kat = KatClient.getInstance();
		MinecraftClient mc = MinecraftClient.getInstance();
		if (kat != null && mc != null && entity == mc.player) {
			FreelookModule freelook = kat.getModuleManager().get(FreelookModule.class);
			if (freelook != null && freelook.isActive()) {
				return freelook.getCameraPitch();
			}
		}
		return entity.getPitch(tickProgress);
	}
}
