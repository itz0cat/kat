package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.util.InventoryUtil;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InventorySortModule extends Module {
	public InventorySortModule() {
		super("Inventory Sort", "Adds a Sort button to inventory and chest screens", Category.INVENTORY);
	}

	public void sortScreen(HandledScreen<?> screen) {
		if (!isEnabled() || !isPlayerReady() || screen == null) {
			return;
		}
		ScreenHandler handler = screen.getScreenHandler();
		if (handler == null || !InventoryUtil.isQueueEmpty()) {
			return;
		}
		List<Slot> targetSlots = new ArrayList<>();
		if (handler instanceof PlayerScreenHandler) {
			// Sort main inventory (inv indices 9..35)
			for (Slot slot : handler.slots) {
				if (slot.inventory instanceof PlayerInventory && slot.getIndex() >= 9 && slot.getIndex() <= 35) {
					targetSlots.add(slot);
				}
			}
		} else {
			// Sort non-player container slots
			for (Slot slot : handler.slots) {
				if (!(slot.inventory instanceof PlayerInventory)) {
					targetSlots.add(slot);
				}
			}
		}
		if (targetSlots.size() < 2) {
			return;
		}

		// Simulate state on a copy of stacks and emit 1-click-per-tick steps
		int n = targetSlots.size();
		ItemStack[] sim = new ItemStack[n];
		for (int i = 0; i < n; i++) {
			sim[i] = targetSlots.get(i).getStack().copy();
		}

		// Step 1: Merge partial stacks of identical items
		for (int i = 0; i < n; i++) {
			if (sim[i].isEmpty() || sim[i].getCount() >= sim[i].getMaxCount()) {
				continue;
			}
			for (int j = i + 1; j < n; j++) {
				if (sim[j].isEmpty()) {
					continue;
				}
				if (ItemStack.areItemsAndComponentsEqual(sim[i], sim[j])) {
					int space = sim[i].getMaxCount() - sim[i].getCount();
					if (space <= 0) {
						break;
					}
					int move = Math.min(space, sim[j].getCount());
					int slotI = targetSlots.get(i).id;
					int slotJ = targetSlots.get(j).id;
					InventoryUtil.queueClick(handler.syncId, slotJ, 0, SlotActionType.PICKUP);
					InventoryUtil.queueClick(handler.syncId, slotI, 0, SlotActionType.PICKUP);
					if (sim[j].getCount() > move) {
						InventoryUtil.queueClick(handler.syncId, slotJ, 0, SlotActionType.PICKUP);
					}
					sim[i].increment(move);
					sim[j].decrement(move);
				}
			}
		}

		// Step 2: Build desired order (by item id asc, then count desc)
		List<Integer> order = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			order.add(i);
		}
		List<ItemStack> desired = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			if (!sim[i].isEmpty()) {
				desired.add(sim[i].copy());
			}
		}
		desired.sort(Comparator
			.comparing(InventoryUtil::itemKey)
			.thenComparing(Comparator.comparingInt(ItemStack::getCount).reversed()));
		while (desired.size() < n) {
			desired.add(ItemStack.EMPTY);
		}

		// Selection swap into sorted positions
		for (int i = 0; i < n; i++) {
			ItemStack want = desired.get(i);
			if (ItemStack.areEqual(sim[i], want)) {
				continue;
			}
			int found = -1;
			for (int j = i + 1; j < n; j++) {
				if (ItemStack.areEqual(sim[j], want)) {
					found = j;
					break;
				}
			}
			if (found < 0) {
				continue;
			}
			int slotI = targetSlots.get(i).id;
			int slotF = targetSlots.get(found).id;
			if (!sim[found].isEmpty()) {
				InventoryUtil.queueClick(handler.syncId, slotF, 0, SlotActionType.PICKUP);
				InventoryUtil.queueClick(handler.syncId, slotI, 0, SlotActionType.PICKUP);
				if (!sim[i].isEmpty()) {
					InventoryUtil.queueClick(handler.syncId, slotF, 0, SlotActionType.PICKUP);
				}
			}
			ItemStack tmp = sim[i];
			sim[i] = sim[found];
			sim[found] = tmp;
		}
	}
}
