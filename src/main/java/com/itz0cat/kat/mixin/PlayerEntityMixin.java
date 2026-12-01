package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.utility.ScreenshotHelperModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {
	@Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true)
	private void kat$maskOwnName(CallbackInfoReturnable<Text> cir) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc == null || (Object) this != mc.player) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ScreenshotHelperModule helper = kat.getModuleManager().get(ScreenshotHelperModule.class);
		if (helper != null && helper.shouldHideOwnName()) {
			cir.setReturnValue(Text.literal("Player"));
		}
	}
}
