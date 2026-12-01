package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.InventoryUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

public class AutoRefillModule extends Module {
	private final NumberSetting threshold = number("Refill Threshold", "Refill when held stack count drops to or below this", 1, 0, 16, 1);

	private int lastSelectedSlot = -1;
	private ItemStack lastSelectedStack;
	private int cooldownTicks;

	public AutoRefillModule() {
		super("Auto Refill", "Refills your held hotbar slot from main inventory when depleted", Category.INVENTORY);
	}

	@Override
	protected void onDisable() {
		lastSelectedSlot = -1;
		lastSelectedStack = ItemStack.EMPTY;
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

		int selected = mc.player.getInventory().getSelectedSlot();
		ItemStack current = mc.player.getMainHandStack();
		ScreenHandler handler = mc.player.playerScreenHandler;
		if (mc.player.currentScreenHandler != handler) {
			lastSelectedSlot = selected;
			lastSelectedStack = current.copy();
			return;
		}

		if (selected == lastSelectedSlot && lastSelectedStack != null && !lastSelectedStack.isEmpty()) {
			boolean emptied = current.isEmpty();
			boolean lowSame = !current.isEmpty()
				&& ItemStack.areItemsAndComponentsEqual(current, lastSelectedStack)
				&& current.getCount() <= threshold.asInt()
				&& current.getCount() < current.getMaxCount()
				&& current.getMaxCount() > 1;
			if (emptied || lowSame) {
				ItemStack target = emptied ? lastSelectedStack : current;
				int sourceInvIndex = findMatchingInventorySlot(target);
				if (sourceInvIndex >= 9) {
					int srcSlotId = InventoryUtil.findPlayerSlotId(handler, mc, sourceInvIndex);
					if (srcSlotId >= 0) {
						if (emptied) {
							InventoryUtil.queueClick(handler.syncId, srcSlotId, selected, SlotActionType.SWAP);
						} else {
							int hotbarSlotId = InventoryUtil.findPlayerSlotId(handler, mc, selected);
							if (hotbarSlotId >= 0) {
								InventoryUtil.queueClick(handler.syncId, srcSlotId, 0, SlotActionType.PICKUP);
								InventoryUtil.queueClick(handler.syncId, hotbarSlotId, 0, SlotActionType.PICKUP);
								InventoryUtil.queueClick(handler.syncId, srcSlotId, 0, SlotActionType.PICKUP);
							}
						}
						cooldownTicks = 5;
					}
				}
			}
		}

		lastSelectedSlot = selected;
		lastSelectedStack = current.copy();
	}

	private int findMatchingInventorySlot(ItemStack target) {
		for (int i = 9; i < 36; i++) {
			ItemStack s = mc.player.getInventory().getStack(i);
			if (!s.isEmpty() && ItemStack.areItemsAndComponentsEqual(s, target)) {
				return i;
			}
		}
		return -1;
	}
}
