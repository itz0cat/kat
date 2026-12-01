package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.movement.PerspectiveLockModule;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GameOptions.class)
public class GameOptionsMixin {
	@ModifyVariable(method = "setPerspective", at = @At("HEAD"), argsOnly = true)
	private Perspective kat$skipFrontPerspective(Perspective perspective) {
		if (perspective == Perspective.THIRD_PERSON_FRONT) {
			KatClient kat = KatClient.getInstance();
			if (kat != null) {
				PerspectiveLockModule mod = kat.getModuleManager().get(PerspectiveLockModule.class);
				if (mod != null && mod.isEnabled()) {
					return Perspective.FIRST_PERSON;
				}
			}
		}
		return perspective;
	}
}
