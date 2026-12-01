package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.util.InventoryUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class TotemRefillModule extends Module {
	private int cooldownTicks;

	public TotemRefillModule() {
		super("Totem Refill", "Automatically moves a Totem of Undying into your offhand when empty", Category.INVENTORY);
	}

	@Override
	protected void onDisable() {
		cooldownTicks = 0;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.currentScreen != null) {
			return;
		}
		if (cooldownTicks > 0) {
			cooldownTicks--;
			return;
		}
		if (!InventoryUtil.isQueueEmpty()) {
			return;
		}
		ItemStack offhand = mc.player.getEquippedStack(EquipmentSlot.OFFHAND);
		if (!offhand.isEmpty()) {
			return;
		}
		ScreenHandler handler = mc.player.playerScreenHandler;
		if (mc.player.currentScreenHandler != handler) {
			return;
		}

		for (int i = 0; i < 36; i++) {
			ItemStack stack = mc.player.getInventory().getStack(i);
			if (!stack.isEmpty() && stack.isOf(Items.TOTEM_OF_UNDYING)) {
				int slotId = InventoryUtil.findPlayerSlotId(handler, mc, i);
				if (slotId >= 0) {
					// Slot 45 in PlayerScreenHandler is offhand; SWAP button 40 swaps with offhand in 1 click!
					InventoryUtil.queueClick(handler.syncId, slotId, 40, SlotActionType.SWAP);
					cooldownTicks = 6;
				}
				return;
			}
		}
	}
}
