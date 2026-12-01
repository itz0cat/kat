package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ChatUtil;
import com.itz0cat.kat.util.NotificationUtil;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

import java.util.HashMap;
import java.util.Map;

public class DurabilityWarningModule extends Module {
	private final NumberSetting thresholdPct = number("Threshold (%)", "Warn when durability drops below this percent", 15, 5, 50, 5);
	private final BoolSetting playSound = bool("Play Sound", "Play warning chime when triggered", true);
	private final BoolSetting chatAlert = bool("Chat Alert", "Also post a warning in chat", true);

	private final Map<EquipmentSlot, Boolean> warnedSlots = new HashMap<>();

	public DurabilityWarningModule() {
		super("Durability Warning", "Alerts you with a toast and sound when gear durability is low", Category.INVENTORY);
	}

	@Override
	protected void onDisable() {
		warnedSlots.clear();
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			return;
		}
		EquipmentSlot[] slots = {
			EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
			EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
		};
		double thresh = thresholdPct.get();
		for (EquipmentSlot slot : slots) {
			ItemStack stack = mc.player.getEquippedStack(slot);
			if (stack.isEmpty() || !stack.isDamageable() || stack.getMaxDamage() <= 0) {
				warnedSlots.put(slot, false);
				continue;
			}
			int rem = Math.max(0, stack.getMaxDamage() - stack.getDamage());
			double pct = (rem * 100.0) / stack.getMaxDamage();
			boolean alreadyWarned = warnedSlots.getOrDefault(slot, false);
			if (pct <= thresh) {
				if (!alreadyWarned) {
					warnedSlots.put(slot, true);
					String msg = stack.getName().getString() + " (" + Math.round(pct) + "% left)";
					NotificationUtil.warn("Low Durability", msg);
					if (chatAlert.isEnabled()) {
						ChatUtil.warn("Low durability: " + msg);
					}
					if (playSound.isEnabled() && mc.getSoundManager() != null) {
						mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.7f));
					}
				}
			} else if (pct > thresh + 5.0) {
				warnedSlots.put(slot, false);
			}
		}
	}
}
