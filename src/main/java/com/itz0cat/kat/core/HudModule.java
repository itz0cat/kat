package com.itz0cat.kat.core;

import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.List;
import java.util.Locale;

public abstract class HudModule extends Module implements HudElement {
	protected final NumberSetting scale = number("Scale", "HUD element scale", 1.0, 0.5, 2.5, 0.1);
	protected final ColorSetting textColor = color("Color", "Primary text color", 0xFFFFFFFF);
	protected final BoolSetting background = bool("Background", "Draw translucent background behind HUD", true);
	protected final BoolSetting shadow = bool("Shadow", "Draw drop shadow under text", true);

	private final String hudId;
	private final int defaultX;
	private final int defaultY;
	private int hudX;
	private int hudY;
	protected int lastWidth = 80;
	protected int lastHeight = 14;

	protected HudModule(String name, String description, int defaultX, int defaultY) {
		super(name, description, Category.HUD);
		this.hudId = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_");
		this.defaultX = defaultX;
		this.defaultY = defaultY;
		this.hudX = defaultX;
		this.hudY = defaultY;
		this.scale.setOnChange(() -> notifyChange());
	}

	@Override
	public String getHudId() {
		return hudId;
	}

	@Override
	public String getHudTitle() {
		return getName();
	}

	@Override
	public int getHudX() {
		return hudX;
	}

	@Override
	public void setHudX(int x) {
		int clamped = Math.max(0, x);
		if (this.hudX != clamped) {
			this.hudX = clamped;
			notifyChange();
		}
	}

	@Override
	public int getHudY() {
		return hudY;
	}

	@Override
	public void setHudY(int y) {
		int clamped = Math.max(0, y);
		if (this.hudY != clamped) {
			this.hudY = clamped;
			notifyChange();
		}
	}

	@Override
	public int getDefaultX() {
		return defaultX;
	}

	@Override
	public int getDefaultY() {
		return defaultY;
	}

	@Override
	public int getHudWidth() {
		return lastWidth;
	}

	@Override
	public int getHudHeight() {
		return lastHeight;
	}

	@Override
	public float getHudScale() {
		return scale.asFloat();
	}

	@Override
	public void setHudScale(float s) {
		scale.set((double) MathUtil.clamp(s, (float) scale.getMin(), (float) scale.getMax()));
	}

	@Override
	public boolean isHudActive() {
		return isEnabled();
	}

	@Override
	public void renderHud(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		try {
			drawHudContent(context, tickCounter, preview);
		} catch (Throwable t) {
			failSafely("HUD render", t);
		}
	}

	protected abstract void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview);

	protected void beginScaled(DrawContext context) {
		float s = getHudScale();
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((float) hudX, (float) hudY);
		context.getMatrices().scale(s, s);
	}

	protected void endScaled(DrawContext context) {
		context.getMatrices().popMatrix();
	}

	protected void drawTextBox(DrawContext context, List<String> lines) {
		if (mc == null || mc.textRenderer == null || lines == null || lines.isEmpty()) {
			return;
		}
		TextRenderer tr = mc.textRenderer;
		int padX = 4;
		int padY = 3;
		int lineStep = tr.fontHeight + 2;
		int maxW = 0;
		for (String line : lines) {
			int w = tr.getWidth(line);
			if (w > maxW) {
				maxW = w;
			}
		}
		int boxW = maxW + padX * 2;
		int boxH = lines.size() * lineStep - 2 + padY * 2;
		this.lastWidth = Math.max(20, boxW);
		this.lastHeight = Math.max(12, boxH);

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		int y = padY;
		int col = textColor.getArgb();
		boolean sh = shadow.isEnabled();
		for (String line : lines) {
			context.drawText(tr, line, padX, y, col, sh);
			y += lineStep;
		}
		endScaled(context);
	}
}
