package com.itz0cat.kat.gui;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class HudEditorScreen extends Screen {
	private final Screen parent;
	private HudElement selected;
	private HudElement dragging;
	private int dragOffsetX;
	private int dragOffsetY;

	private ButtonWidget snapButton;
	private ButtonWidget scaleLabelButton;

	public HudEditorScreen(Screen parent) {
		super(Text.literal("HUD Editor"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		clearChildren();

		KatClient kat = KatClient.getInstance();
		HudManager hm = kat != null ? kat.getHudManager() : null;
		if (selected == null && hm != null && !hm.getElements().isEmpty()) {
			selected = hm.getElements().get(0);
		}

		int barY = height - 30;
		int cx = width / 2;

		addDrawableChild(ButtonWidget.builder(Text.literal("Scale -"), btn -> adjustScale(-0.1f))
			.dimensions(cx - 186, barY, 54, 22).build());

		scaleLabelButton = addDrawableChild(ButtonWidget.builder(Text.literal(getScaleLabel()), btn -> {
		}).dimensions(cx - 128, barY, 50, 22).build());
		scaleLabelButton.active = false;

		addDrawableChild(ButtonWidget.builder(Text.literal("Scale +"), btn -> adjustScale(0.1f))
			.dimensions(cx - 74, barY, 54, 22).build());

		snapButton = addDrawableChild(ButtonWidget.builder(Text.literal(getSnapLabel()), btn -> {
			if (hm != null) {
				hm.setSnapToGrid(!hm.isSnapToGrid());
				if (kat.getConfigManager() != null) {
					kat.getConfigManager().markDirty();
				}
				btn.setMessage(Text.literal(getSnapLabel()));
			}
		}).dimensions(cx - 16, barY, 68, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Reset"), btn -> {
			if (selected != null) {
				selected.resetHudPosition();
				updateLabels();
			}
		}).dimensions(cx + 56, barY, 46, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Reset All"), btn -> {
			if (hm != null) {
				hm.resetAll();
				updateLabels();
			}
		}).dimensions(cx + 106, barY, 62, 22).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> close())
			.dimensions(cx + 172, barY, 46, 22).build());
	}

	private void adjustScale(float delta) {
		if (selected == null) {
			return;
		}
		selected.setHudScale(selected.getHudScale() + delta);
		updateLabels();
	}

	private void updateLabels() {
		if (scaleLabelButton != null) {
			scaleLabelButton.setMessage(Text.literal(getScaleLabel()));
		}
		if (snapButton != null) {
			snapButton.setMessage(Text.literal(getSnapLabel()));
		}
	}

	private String getScaleLabel() {
		if (selected == null) {
			return "1.0x";
		}
		return String.format("%.1fx", selected.getHudScale());
	}

	private String getSnapLabel() {
		KatClient kat = KatClient.getInstance();
		boolean snap = kat != null && kat.getHudManager().isSnapToGrid();
		return snap ? "Snap: ON" : "Snap: OFF";
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0x80080A12);

		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			HudManager hm = kat.getHudManager();
			if (hm.isSnapToGrid()) {
				int step = Math.max(8, hm.getGridSize() * 4);
				for (int gx = 0; gx < width; gx += step) {
					context.fill(gx, 0, gx + 1, height, 0x18FFFFFF);
				}
				for (int gy = 0; gy < height; gy += step) {
					context.fill(0, gy, width, gy + 1, 0x18FFFFFF);
				}
			}

			RenderTickCounter counter = RenderTickCounter.ZERO;
			List<HudElement> elements = hm.getElements();
			for (HudElement el : elements) {
				try {
					el.renderHud(context, counter, true);
				} catch (Throwable ignored) {
				}
				int w = Math.max(20, Math.round(el.getHudWidth() * el.getHudScale()));
				int h = Math.max(12, Math.round(el.getHudHeight() * el.getHudScale()));
				int x = el.getHudX();
				int y = el.getHudY();
				boolean isSel = el == selected;
				int border = isSel ? KatTheme.accent() : (el.isHudActive() ? 0xAAFFFFFF : 0x669CA3AF);
				KatTheme.drawBorder(context, x - 1, y - 1, w + 2, h + 2, border);
				if (isSel) {
					context.fill(x, Math.max(0, y - 11), x + textRenderer.getWidth(el.getHudTitle()) + 6, y - 1,
						ColorUtil.withAlpha(KatTheme.accent(), 200));
					context.drawText(textRenderer, el.getHudTitle(), x + 3, Math.max(1, y - 10), KatTheme.TEXT_PRIMARY, false);
				}
			}
		}

		// Bottom toolbar backdrop
		context.fill(0, height - 36, width, height, 0xCC0D0E16);
		context.fill(0, height - 36, width, height - 35, KatTheme.BORDER_SUBTLE);
		context.drawCenteredTextWithShadow(textRenderer, "Drag HUD boxes to move • Tap to select", width / 2, 8, KatTheme.TEXT_PRIMARY);

		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return false;
		}
		List<HudElement> elements = kat.getHudManager().getElements();
		for (int i = elements.size() - 1; i >= 0; i--) {
			HudElement el = elements.get(i);
			int w = Math.max(20, Math.round(el.getHudWidth() * el.getHudScale()));
			int h = Math.max(12, Math.round(el.getHudHeight() * el.getHudScale()));
			int x = el.getHudX();
			int y = el.getHudY();
			if (click.x() >= x - 2 && click.x() <= x + w + 2 && click.y() >= y - 2 && click.y() <= y + h + 2) {
				selected = el;
				dragging = el;
				dragOffsetX = (int) Math.round(click.x()) - x;
				dragOffsetY = (int) Math.round(click.y()) - y;
				updateLabels();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (dragging != null) {
			KatClient kat = KatClient.getInstance();
			int rawX = (int) Math.round(click.x()) - dragOffsetX;
			int rawY = (int) Math.round(click.y()) - dragOffsetY;
			if (kat != null) {
				rawX = kat.getHudManager().snapCoordinate(rawX);
				rawY = kat.getHudManager().snapCoordinate(rawY);
			}
			int w = Math.max(20, Math.round(dragging.getHudWidth() * dragging.getHudScale()));
			int h = Math.max(12, Math.round(dragging.getHudHeight() * dragging.getHudScale()));
			dragging.setHudX(MathUtil.clamp(rawX, 0, Math.max(0, width - w)));
			dragging.setHudY(MathUtil.clamp(rawY, 0, Math.max(0, height - 40 - h)));
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
			close();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void close() {
		KatClient kat = KatClient.getInstance();
		if (kat != null && kat.getConfigManager() != null) {
			kat.getConfigManager().save();
		}
		if (client != null) {
			client.setScreen(parent);
		}
	}
}
