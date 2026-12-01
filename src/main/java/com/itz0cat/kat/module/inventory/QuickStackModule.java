package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.InventoryUtil;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.HashSet;
import java.util.Set;

public class QuickStackModule extends Module {
	private final BoolSetting includeHotbar = bool("Include Hotbar", "Also quick-stack items from your hotbar", false);

	public QuickStackModule() {
		super("Quick Stack", "Adds a Quick Stack button to move matching items into containers", Category.INVENTORY);
	}

	public void quickStack(HandledScreen<?> screen) {
		if (!isEnabled() || !isPlayerReady() || screen == null) {
			return;
		}
		ScreenHandler handler = screen.getScreenHandler();
		if (handler == null || handler instanceof PlayerScreenHandler || !InventoryUtil.isQueueEmpty()) {
			return;
		}

		Set<String> containerItems = new HashSet<>();
		for (Slot slot : handler.slots) {
			if (!(slot.inventory instanceof PlayerInventory) && slot.hasStack()) {
				containerItems.add(InventoryUtil.itemKey(slot.getStack()));
			}
		}
		if (containerItems.isEmpty()) {
			return;
		}

		for (Slot slot : handler.slots) {
			if (slot.inventory instanceof PlayerInventory && slot.hasStack()) {
				int idx = slot.getIndex();
				if (!includeHotbar.isEnabled() && idx < 9) {
					continue;
				}
				ItemStack stack = slot.getStack();
				if (containerItems.contains(InventoryUtil.itemKey(stack))) {
					InventoryUtil.queueClick(handler.syncId, slot.id, 0, SlotActionType.QUICK_MOVE);
				}
			}
		}
	}
}
