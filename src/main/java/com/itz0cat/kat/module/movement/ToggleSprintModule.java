package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class ToggleSprintModule extends Module implements HudElement {
	private final BoolSetting showHud = bool("Show Indicator", "Display 'Sprinting (Toggled)' on HUD", true);
	private final NumberSetting scale = number("Scale", "HUD indicator scale", 1.0, 0.5, 2.5, 0.1);
	private final ColorSetting textColor = color("Color", "Indicator text color", 0xFFFFFFFF);
	private final BoolSetting background = bool("Background", "Draw background behind indicator", true);
	private final BoolSetting shadow = bool("Shadow", "Draw text shadow", true);

	private int hudX = 6;
	private int hudY = 310;
	private int lastW = 100;
	private int lastH = 14;

	public ToggleSprintModule() {
		super("Toggle Sprint", "Automatically keeps sprinting while moving forward", Category.MOVEMENT);
	}

	@Override
	protected void onDisable() {
		if (mc != null && mc.player != null && !mc.options.sprintKey.isPressed()) {
			mc.player.setSprinting(false);
		}
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			return;
		}
		boolean forward = mc.player.input != null && mc.player.input.playerInput.forward();
		boolean canSprint = forward
			&& !mc.player.isSneaking()
			&& !mc.player.horizontalCollision
			&& !mc.player.isUsingItem()
			&& mc.player.getHungerManager().getFoodLevel() > 6;
		if (canSprint) {
			mc.player.setSprinting(true);
		}
	}

	@Override
	public String getHudId() {
		return "toggle_sprint";
	}

	@Override
	public String getHudTitle() {
		return "Toggle Sprint";
	}

	@Override
	public int getHudX() {
		return hudX;
	}

	@Override
	public void setHudX(int x) {
		this.hudX = Math.max(0, x);
		notifyChange();
	}

	@Override
	public int getHudY() {
		return hudY;
	}

	@Override
	public void setHudY(int y) {
		this.hudY = Math.max(0, y);
		notifyChange();
	}

	@Override
	public int getDefaultX() {
		return 6;
	}

	@Override
	public int getDefaultY() {
		return 310;
	}

	@Override
	public int getHudWidth() {
		return lastW;
	}

	@Override
	public int getHudHeight() {
		return lastH;
	}

	@Override
	public float getHudScale() {
		return scale.asFloat();
	}

	@Override
	public void setHudScale(float s) {
		scale.set((double) MathUtil.clamp(s, 0.5f, 2.5f));
	}

	@Override
	public boolean isHudActive() {
		return isEnabled() && showHud.isEnabled();
	}

	@Override
	public void renderHud(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		if (!preview && (!isEnabled() || !showHud.isEnabled())) {
			return;
		}
		String text = "Sprinting (Toggled)";
		int padX = 4;
		int padY = 3;
		int w = mc.textRenderer.getWidth(text) + padX * 2;
		int h = mc.textRenderer.fontHeight + padY * 2;
		this.lastW = w;
		this.lastH = h;

		float s = getHudScale();
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((float) hudX, (float) hudY);
		context.getMatrices().scale(s, s);
		if (background.isEnabled()) {
			context.fill(0, 0, w, h, ColorUtil.argb(135, 16, 16, 24));
		}
		context.drawText(mc.textRenderer, text, padX, padY, textColor.getArgb(), shadow.isEnabled());
		context.getMatrices().popMatrix();
	}
}
