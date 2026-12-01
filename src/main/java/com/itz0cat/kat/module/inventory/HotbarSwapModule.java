package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.InventoryUtil;
import com.itz0cat.kat.util.NotificationUtil;
import net.minecraft.client.util.InputUtil;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class HotbarSwapModule extends Module {
	private final KeybindSetting swapKey = addSetting(new KeybindSetting("Swap Key", "Key to swap hotbar with an inventory row", GLFW.GLFW_KEY_H));
	private final NumberSetting row = number("Inventory Row", "Which inventory row (1=top, 2=mid, 3=bottom)", 1, 1, 3, 1);

	private boolean prevDown;

	public HotbarSwapModule() {
		super("Hotbar Swap", "Swaps your hotbar with a chosen inventory row via slot clicks", Category.INVENTORY);
		action("Swap Row Now", "Tap to swap hotbar with selected row (touch-friendly)", this::triggerSwap);
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.getWindow() == null || mc.currentScreen != null) {
			prevDown = false;
			return;
		}
		boolean down = swapKey.isBound() && InputUtil.isKeyPressed(mc.getWindow(), swapKey.get());
		if (down && !prevDown) {
			triggerSwap();
		}
		prevDown = down;
	}

	public void triggerSwap() {
		if (!isPlayerReady() || !InventoryUtil.isQueueEmpty()) {
			return;
		}
		ScreenHandler handler = mc.player.playerScreenHandler;
		if (mc.player.currentScreenHandler != handler) {
			return;
		}
		int startInvIdx = row.asInt() * 9; // row 1 -> 9..17, row 2 -> 18..26, row 3 -> 27..35
		for (int i = 0; i < 9; i++) {
			int slotId = InventoryUtil.findPlayerSlotId(handler, mc, startInvIdx + i);
			if (slotId >= 0) {
				InventoryUtil.queueClick(handler.syncId, slotId, i, SlotActionType.SWAP);
			}
		}
		NotificationUtil.info("Hotbar Swap", "Swapping hotbar with row " + row.asInt());
	}
}
