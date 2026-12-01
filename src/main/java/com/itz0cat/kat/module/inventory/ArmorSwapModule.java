package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.util.InventoryUtil;
import com.itz0cat.kat.util.NotificationUtil;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class ArmorSwapModule extends Module {
	private final KeybindSetting equipKey = addSetting(new KeybindSetting("Equip Key", "Key to equip the best armor from inventory", GLFW.GLFW_KEY_G));

	private boolean prevDown;

	public ArmorSwapModule() {
		super("Armor Swap", "Equips the best armor in your inventory by defense and protection", Category.INVENTORY);
		action("Equip Best Armor Now", "Tap to equip best armor immediately (touch-friendly)", this::equipBestArmor);
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.getWindow() == null || mc.currentScreen != null) {
			prevDown = false;
			return;
		}
		boolean down = equipKey.isBound() && InputUtil.isKeyPressed(mc.getWindow(), equipKey.get());
		if (down && !prevDown) {
			equipBestArmor();
		}
		prevDown = down;
	}

	public void equipBestArmor() {
		if (!isPlayerReady() || !InventoryUtil.isQueueEmpty()) {
			return;
		}
		ScreenHandler handler = mc.player.playerScreenHandler;
		if (mc.player.currentScreenHandler != handler) {
			return;
		}
		EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		int[] handlerArmorSlotIds = {5, 6, 7, 8};

		boolean queuedAny = false;
		for (int a = 0; a < armorSlots.length; a++) {
			EquipmentSlot eqSlot = armorSlots[a];
			ItemStack equipped = mc.player.getEquippedStack(eqSlot);
			double bestScore = InventoryUtil.scoreArmor(equipped);
			int bestInvIdx = -1;

			for (int i = 0; i < 36; i++) {
				ItemStack candidate = mc.player.getInventory().getStack(i);
				if (InventoryUtil.getArmorSlot(candidate) == eqSlot) {
					double s = InventoryUtil.scoreArmor(candidate);
					if (s > bestScore) {
						bestScore = s;
						bestInvIdx = i;
					}
				}
			}

			if (bestInvIdx >= 0) {
				int srcSlotId = InventoryUtil.findPlayerSlotId(handler, mc, bestInvIdx);
				if (srcSlotId >= 0) {
					InventoryUtil.queueClick(handler.syncId, srcSlotId, 0, SlotActionType.PICKUP);
					InventoryUtil.queueClick(handler.syncId, handlerArmorSlotIds[a], 0, SlotActionType.PICKUP);
					if (!equipped.isEmpty()) {
						InventoryUtil.queueClick(handler.syncId, srcSlotId, 0, SlotActionType.PICKUP);
					}
					queuedAny = true;
				}
			}
		}
		if (queuedAny) {
			NotificationUtil.info("Armor Swap", "Equipping best armor");
		}
	}
}
