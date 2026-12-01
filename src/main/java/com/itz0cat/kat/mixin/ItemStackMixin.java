package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.inventory.ShulkerPreviewModule;
import com.itz0cat.kat.module.inventory.ShulkerTooltipData;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(ItemStack.class)
public class ItemStackMixin {
	@Inject(method = "getTooltipData", at = @At("RETURN"), cancellable = true)
	private void kat$shulkerTooltipData(CallbackInfoReturnable<Optional<TooltipData>> cir) {
		if (cir.getReturnValue().isPresent()) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ShulkerPreviewModule mod = kat.getModuleManager().get(ShulkerPreviewModule.class);
		if (mod != null && mod.isEnabled()) {
			Optional<ShulkerTooltipData> data = mod.buildTooltip((ItemStack) (Object) this);
			if (data.isPresent()) {
				cir.setReturnValue(Optional.of(data.get()));
			}
		}
	}
}
