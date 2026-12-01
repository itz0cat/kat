package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ArmorStatusModule extends HudModule {
	public enum DisplayMode {
		NUMBER,
		PERCENT,
		BAR
	}

	private final EnumSetting<DisplayMode> mode = enumSetting("Display", "Durability display style", DisplayMode.NUMBER);
	private final BoolSetting showHands = bool("Include Hands", "Also show mainhand and offhand items", true);

	public ArmorStatusModule() {
		super("Armor Status", "Displays equipped armor and optional held item durability", 6, 90);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		List<ItemStack> items = new ArrayList<>();
		if (isPlayerReady()) {
			EquipmentSlot[] slots = showHands.isEnabled()
				? new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND}
				: new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
			for (EquipmentSlot slot : slots) {
				ItemStack stack = mc.player.getEquippedStack(slot);
				if (!stack.isEmpty()) {
					items.add(stack);
				}
			}
		} else if (preview) {
			items.add(new ItemStack(Items.DIAMOND_HELMET));
			items.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
			items.add(new ItemStack(Items.DIAMOND_LEGGINGS));
			items.add(new ItemStack(Items.DIAMOND_BOOTS));
		}

		if (items.isEmpty()) {
			if (!preview) {
				return;
			}
			items.add(new ItemStack(Items.DIAMOND_CHESTPLATE));
		}

		int rowH = 18;
		int maxTextW = 28;
		List<String> labels = new ArrayList<>(items.size());
		for (ItemStack stack : items) {
			String lbl = formatDurability(stack);
			labels.add(lbl);
			int w = mc.textRenderer.getWidth(lbl);
			if (w > maxTextW) {
				maxTextW = w;
			}
		}

		int boxW = 22 + maxTextW + 6;
		int boxH = items.size() * rowH + 4;
		this.lastWidth = Math.max(40, boxW);
		this.lastHeight = Math.max(18, boxH);

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		int y = 2;
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			context.drawItem(stack, 2, y);
			if (mode.get() == DisplayMode.BAR && stack.isDamageable()) {
				int maxD = stack.getMaxDamage();
				int rem = Math.max(0, maxD - stack.getDamage());
				float ratio = maxD > 0 ? (float) rem / maxD : 1f;
				int barW = boxW - 26;
				context.fill(22, y + 6, 22 + barW, y + 11, 0xFF1F2937);
				int barCol = ratio > 0.5f ? 0xFF4ADE80 : (ratio > 0.2f ? 0xFFFACC15 : 0xFFF87171);
				context.fill(22, y + 6, 22 + Math.round(barW * ratio), y + 11, barCol);
			} else {
				String lbl = labels.get(i);
				int col = getDurabilityColor(stack);
				context.drawText(mc.textRenderer, lbl, 22, y + 5, col, shadow.isEnabled());
			}
			y += rowH;
		}
		endScaled(context);
	}

	private String formatDurability(ItemStack stack) {
		if (!stack.isDamageable()) {
			return stack.getCount() > 1 ? ("x" + stack.getCount()) : "";
		}
		int max = stack.getMaxDamage();
		int rem = Math.max(0, max - stack.getDamage());
		if (mode.get() == DisplayMode.PERCENT) {
			int pct = max > 0 ? Math.round(rem * 100.0f / max) : 100;
			return pct + "%";
		}
		return Integer.toString(rem);
	}

	private int getDurabilityColor(ItemStack stack) {
		if (!stack.isDamageable() || stack.getMaxDamage() <= 0) {
			return textColor.getArgb();
		}
		float ratio = (float) (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage();
		if (ratio > 0.5f) {
			return textColor.getArgb();
		}
		return ratio > 0.2f ? 0xFFFACC15 : 0xFFF87171;
	}
}
