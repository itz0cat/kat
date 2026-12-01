package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ItemCounterModule extends HudModule {
	public ItemCounterModule() {
		super("Item Counter", "Displays total inventory count of your held item", 110, 116);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		ItemStack held = ItemStack.EMPTY;
		int total = 0;

		if (isPlayerReady()) {
			held = mc.player.getMainHandStack();
			if (held.isEmpty()) {
				if (!preview) {
					return;
				}
				held = new ItemStack(Items.TORCH);
				total = 64;
			} else {
				for (int i = 0; i < mc.player.getInventory().getMainStacks().size(); i++) {
					ItemStack s = mc.player.getInventory().getMainStacks().get(i);
					if (!s.isEmpty() && ItemStack.areItemsEqual(held, s)) {
						total += s.getCount();
					}
				}
				ItemStack offhand = mc.player.getEquippedStack(EquipmentSlot.OFFHAND);
				if (!offhand.isEmpty() && ItemStack.areItemsEqual(held, offhand)) {
					total += offhand.getCount();
				}
			}
		} else if (preview) {
			held = new ItemStack(Items.TORCH);
			total = 64;
		} else {
			return;
		}

		String label = "x" + total;
		int boxW = 24 + mc.textRenderer.getWidth(label) + 6;
		int boxH = 20;
		this.lastWidth = Math.max(36, boxW);
		this.lastHeight = boxH;

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		context.drawItem(held, 2, 2);
		context.drawText(mc.textRenderer, label, 22, 6, textColor.getArgb(), shadow.isEnabled());
		endScaled(context);
	}
}
