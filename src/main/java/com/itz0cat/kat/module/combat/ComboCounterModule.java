package com.itz0cat.kat.module.combat;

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
import net.minecraft.entity.Entity;

public class ComboCounterModule extends Module implements HudElement {
	private final NumberSetting resetSeconds = number("Reset Timeout (s)", "Reset combo after inactivity", 2.0, 1.0, 6.0, 0.5);
	private final NumberSetting scale = number("Scale", "HUD scale", 1.0, 0.5, 2.5, 0.1);
	private final ColorSetting textColor = color("Color", "HUD text color", 0xFFFFFFFF);
	private final BoolSetting background = bool("Background", "Draw translucent background", true);
	private final BoolSetting shadow = bool("Shadow", "Draw text shadow", true);

	private int combo;
	private long lastHitMs;
	private int hudX = 6;
	private int hudY = 330;
	private int lastW = 70;
	private int lastH = 14;

	public ComboCounterModule() {
		super("Combo Counter", "Counts consecutive hits landed without taking damage", Category.COMBAT_QOL);
	}

	public void onPlayerAttack(Entity target) {
		if (!isEnabled() || target == null) {
			return;
		}
		combo++;
		lastHitMs = System.currentTimeMillis();
	}

	@Override
	protected void onDisable() {
		combo = 0;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			combo = 0;
			return;
		}
		if (mc.player.hurtTime > 0) {
			combo = 0;
		} else if (combo > 0 && System.currentTimeMillis() - lastHitMs > (long) (resetSeconds.get() * 1000.0)) {
			combo = 0;
		}
	}

	@Override
	public String getHudId() {
		return "combo_counter";
	}

	@Override
	public String getHudTitle() {
		return "Combo Counter";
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
		return 330;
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
		return isEnabled();
	}

	@Override
	public void renderHud(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null || (!preview && !isEnabled())) {
			return;
		}
		int shown = (!isPlayerReady() && preview) ? 4 : combo;
		String text = "Combo: " + shown;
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
