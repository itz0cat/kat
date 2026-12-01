package com.itz0cat.kat.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.ArrayDeque;
import java.util.Deque;

public final class InventoryUtil {
	private record ClickOp(int syncId, int slotId, int button, SlotActionType action) {
	}

	private static final Deque<ClickOp> QUEUE = new ArrayDeque<>();

	private InventoryUtil() {
	}

	public static void queueClick(int syncId, int slotId, int button, SlotActionType action) {
		if (QUEUE.size() < 256) {
			QUEUE.addLast(new ClickOp(syncId, slotId, button, action));
		}
	}

	public static boolean isQueueEmpty() {
		return QUEUE.isEmpty();
	}

	public static void clearQueue() {
		QUEUE.clear();
	}

	public static void tick(MinecraftClient mc) {
		if (mc == null || mc.player == null || mc.interactionManager == null || QUEUE.isEmpty()) {
			return;
		}
		ScreenHandler handler = mc.player.currentScreenHandler;
		if (handler == null) {
			QUEUE.clear();
			return;
		}
		ClickOp op = QUEUE.peekFirst();
		if (op.syncId() != handler.syncId) {
			QUEUE.clear();
			return;
		}
		QUEUE.removeFirst();
		if (op.slotId() >= 0 && op.slotId() < handler.slots.size()) {
			mc.interactionManager.clickSlot(op.syncId(), op.slotId(), op.button(), op.action(), mc.player);
		}
	}

	public static int findPlayerSlotId(ScreenHandler handler, MinecraftClient mc, int invIndex) {
		if (handler == null || mc == null || mc.player == null) {
			return -1;
		}
		for (Slot slot : handler.slots) {
			if (slot.inventory == mc.player.getInventory() && slot.getIndex() == invIndex) {
				return slot.id;
			}
		}
		return -1;
	}

	public static String itemKey(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return "";
		}
		return Registries.ITEM.getId(stack.getItem()).toString();
	}

	public static EquipmentSlot getArmorSlot(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		EquippableComponent eq = stack.get(DataComponentTypes.EQUIPPABLE);
		if (eq == null) {
			return null;
		}
		EquipmentSlot slot = eq.slot();
		return slot.isArmorSlot() ? slot : null;
	}

	public static double scoreArmor(ItemStack stack) {
		EquipmentSlot slot = getArmorSlot(stack);
		if (slot == null) {
			return -1.0;
		}
		double score = 0.0;
		AttributeModifiersComponent attrs = stack.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
		if (attrs != null) {
			for (AttributeModifiersComponent.Entry entry : attrs.modifiers()) {
				if (entry.slot().matches(slot)) {
					if (entry.attribute().equals(EntityAttributes.ARMOR)) {
						score += entry.modifier().value() * 10.0;
					} else if (entry.attribute().equals(EntityAttributes.ARMOR_TOUGHNESS)) {
						score += entry.modifier().value() * 4.0;
					}
				}
			}
		}
		// Add enchantment bonus (count total enchant levels, weighting protection)
		var ench = stack.getEnchantments();
		for (var entry : ench.getEnchantmentEntries()) {
			String id = entry.getKey().getIdAsString();
			int lvl = entry.getIntValue();
			if (id.contains("protection")) {
				score += lvl * 3.5;
			} else if (id.contains("unbreaking") || id.contains("mending")) {
				score += lvl * 1.0;
			} else {
				score += lvl * 0.5;
			}
		}
		return score;
	}
}
