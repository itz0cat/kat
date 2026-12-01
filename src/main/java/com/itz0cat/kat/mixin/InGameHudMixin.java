package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.inventory.HotbarItemNamesModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	@Shadow
	private int heldItemTooltipFade;

	@Unique
	private int kat$lastBoostedSourceFade = -1;

	@Inject(method = "renderHeldItemTooltip", at = @At("HEAD"))
	private void kat$extendHeldItemTooltip(DrawContext context, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		HotbarItemNamesModule mod = kat.getModuleManager().get(HotbarItemNamesModule.class);
		if (mod != null && mod.isEnabled()) {
			if (heldItemTooltipFade == 40 && kat$lastBoostedSourceFade != 40) {
				heldItemTooltipFade = mod.getExtraTicks();
			}
			kat$lastBoostedSourceFade = heldItemTooltipFade;
		}
	}
}
