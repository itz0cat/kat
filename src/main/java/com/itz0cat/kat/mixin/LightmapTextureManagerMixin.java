package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.movement.FullbrightModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
	@Shadow
	@Final
	private MinecraftClient client;

	@SuppressWarnings("unchecked")
	@Redirect(
		method = "update",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;")
	)
	private Object kat$overrideGamma(SimpleOption<?> option) {
		Object original = option.getValue();
		if (client != null && client.options != null && option == client.options.getGamma() && original instanceof Number num) {
			KatClient kat = KatClient.getInstance();
			if (kat != null) {
				FullbrightModule fb = kat.getModuleManager().get(FullbrightModule.class);
				if (fb != null && fb.isEnabled()) {
					return Math.max(num.doubleValue(), fb.getTargetGamma());
				}
			}
		}
		return original;
	}
}
