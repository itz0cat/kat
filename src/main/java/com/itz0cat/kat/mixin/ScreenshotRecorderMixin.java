package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.utility.ScreenshotHelperModule;
import net.minecraft.client.util.ScreenshotRecorder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;

@Mixin(ScreenshotRecorder.class)
public class ScreenshotRecorderMixin {
	@Inject(method = "getScreenshotFilename", at = @At("RETURN"))
	private static void kat$onScreenshotFilename(File directory, CallbackInfoReturnable<File> cir) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ScreenshotHelperModule helper = kat.getModuleManager().get(ScreenshotHelperModule.class);
		if (helper != null && helper.isEnabled()) {
			helper.onScreenshotScheduled(cir.getReturnValue());
		}
	}
}
