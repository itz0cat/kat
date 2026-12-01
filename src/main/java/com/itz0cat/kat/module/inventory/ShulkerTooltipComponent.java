package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.gui.KatTheme;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ShulkerTooltipComponent implements TooltipComponent {
	private static final int COLS = 9;
	private static final int ROWS = 3;
	private static final int SLOT_SIZE = 18;
	private static final int PADDING = 3;

	private final List<ItemStack> items;

	public ShulkerTooltipComponent(ShulkerTooltipData data) {
		this.items = data.items();
	}

	@Override
	public int getHeight(TextRenderer textRenderer) {
		return ROWS * SLOT_SIZE + PADDING * 2 + 2;
	}

	@Override
	public int getWidth(TextRenderer textRenderer) {
		return COLS * SLOT_SIZE + PADDING * 2;
	}

	@Override
	public void drawItems(TextRenderer textRenderer, int x, int y, int width, int height, DrawContext context) {
		int boxW = getWidth(textRenderer);
		int boxH = ROWS * SLOT_SIZE + PADDING * 2;
		context.fill(x, y, x + boxW, y + boxH, 0xF0141622);
		KatTheme.drawBorder(context, x, y, boxW, boxH, KatTheme.BORDER_SUBTLE);

		for (int idx = 0; idx < COLS * ROWS; idx++) {
			int col = idx % COLS;
			int row = idx / COLS;
			int sx = x + PADDING + col * SLOT_SIZE;
			int sy = y + PADDING + row * SLOT_SIZE;
			context.fill(sx + 1, sy + 1, sx + SLOT_SIZE - 1, sy + SLOT_SIZE - 1, 0x8023273A);
			if (idx < items.size()) {
				ItemStack stack = items.get(idx);
				if (!stack.isEmpty()) {
					context.drawItem(stack, sx + 1, sy + 1);
					context.drawStackOverlay(textRenderer, stack, sx + 1, sy + 1);
				}
			}
		}
	}
}
