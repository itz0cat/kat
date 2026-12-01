package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.world.ClearWeatherTimeLockModule;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldPropertiesMixin {
	@Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
	private void kat$lockVisualTimeOfDay(CallbackInfoReturnable<Long> cir) {
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			ClearWeatherTimeLockModule mod = kat.getModuleManager().get(ClearWeatherTimeLockModule.class);
			if (mod != null && mod.shouldLockTime()) {
				cir.setReturnValue(mod.getLockedTime());
			}
		}
	}
}
