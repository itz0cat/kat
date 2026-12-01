package com.itz0cat.kat.gui;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;

public final class KatTheme {
	public static final int BG_BACKDROP = 0x9908080F;
	public static final int BG_WINDOW = 0xF012131C;
	public static final int BG_SIDEBAR = 0xF0161824;
	public static final int BG_CARD = 0xE61C1F2E;
	public static final int BG_CARD_HOVER = 0xF025293D;
	public static final int BG_INPUT = 0xFF10121B;
	public static final int BORDER_SUBTLE = 0xFF2D324A;
	public static final int TEXT_PRIMARY = 0xFFF3F4F6;
	public static final int TEXT_MUTED = 0xFF9CA3AF;
	public static final int SUCCESS = 0xFF22C55E;
	public static final int WARNING = 0xFFF59E0B;
	public static final int DANGER = 0xFFEF4444;

	private KatTheme() {
	}

	public static int accent() {
		KatClient client = KatClient.getInstance();
		if (client != null && client.getConfigManager() != null) {
			return client.getConfigManager().getAccentColor();
		}
		return 0xFF8A5CF6;
	}

	/**
	 * Draws a dark rounded-look panel using crisp clipped corner fills (pure DrawContext.fill).
	 */
	public static void drawRoundedPanel(DrawContext ctx, int x, int y, int w, int h, int fillColor, int borderColor) {
		if (w <= 4 || h <= 4) {
			ctx.fill(x, y, x + w, y + h, fillColor);
			return;
		}
		// Inner body with 1px chamfered corners
		ctx.fill(x + 1, y, x + w - 1, y + h, fillColor);
		ctx.fill(x, y + 1, x + 1, y + h - 1, fillColor);
		ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, fillColor);

		if ((borderColor >>> 24) > 0) {
			ctx.fill(x + 1, y, x + w - 1, y + 1, borderColor);
			ctx.fill(x + 1, y + h - 1, x + w - 1, y + h, borderColor);
			ctx.fill(x, y + 1, x + 1, y + h - 1, borderColor);
			ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, borderColor);
		}
	}

	public static void drawBorder(DrawContext ctx, int x, int y, int w, int h, int color) {
		if (w <= 0 || h <= 0) {
			return;
		}
		ctx.fill(x, y, x + w, y + 1, color);
		ctx.fill(x, y + h - 1, x + w, y + h, color);
		ctx.fill(x, y, x + 1, y + h, color);
		ctx.fill(x + w - 1, y, x + w, y + h, color);
	}

	public static int accentSoft() {
		return ColorUtil.withAlpha(accent(), 55);
	}
}
