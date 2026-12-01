package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.world.ClearWeatherTimeLockModule;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public abstract class WorldMixin {
	@Shadow
	public abstract boolean isClient();

	@Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
	private void kat$clearRainVisual(float delta, CallbackInfoReturnable<Float> cir) {
		if (!isClient()) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			ClearWeatherTimeLockModule mod = kat.getModuleManager().get(ClearWeatherTimeLockModule.class);
			if (mod != null && mod.shouldClearWeather()) {
				cir.setReturnValue(0.0f);
			}
		}
	}

	@Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
	private void kat$clearThunderVisual(float delta, CallbackInfoReturnable<Float> cir) {
		if (!isClient()) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			ClearWeatherTimeLockModule mod = kat.getModuleManager().get(ClearWeatherTimeLockModule.class);
			if (mod != null && mod.shouldClearWeather()) {
				cir.setReturnValue(0.0f);
			}
		}
	}
}
