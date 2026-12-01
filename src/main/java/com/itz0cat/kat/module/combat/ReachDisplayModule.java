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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

public class ReachDisplayModule extends Module implements HudElement {
	private final NumberSetting scale = number("Scale", "HUD scale", 1.0, 0.5, 2.5, 0.1);
	private final ColorSetting textColor = color("Color", "HUD text color", 0xFFFFFFFF);
	private final BoolSetting background = bool("Background", "Draw translucent background", true);
	private final BoolSetting shadow = bool("Shadow", "Draw text shadow", true);

	private double lastReach = -1.0;
	private long lastHitMs;
	private int hudX = 6;
	private int hudY = 350;
	private int lastW = 80;
	private int lastH = 14;

	public ReachDisplayModule() {
		super("Reach Display", "Shows the distance of your last entity hit", Category.COMBAT_QOL);
	}

	public void onPlayerAttack(Entity target) {
		if (!isEnabled() || !isPlayerReady() || target == null) {
			return;
		}
		Vec3d eye = mc.player.getEyePos();
		Box box = target.getBoundingBox();
		double cx = MathUtil.clamp(eye.x, box.minX, box.maxX);
		double cy = MathUtil.clamp(eye.y, box.minY, box.maxY);
		double cz = MathUtil.clamp(eye.z, box.minZ, box.maxZ);
		lastReach = eye.distanceTo(new Vec3d(cx, cy, cz));
		lastHitMs = System.currentTimeMillis();
	}

	@Override
	protected void onDisable() {
		lastReach = -1.0;
	}

	@Override
	protected void onTick() {
		if (lastReach >= 0.0 && System.currentTimeMillis() - lastHitMs > 4000L) {
			lastReach = -1.0;
		}
	}

	@Override
	public String getHudId() {
		return "reach_display";
	}

	@Override
	public String getHudTitle() {
		return "Reach Display";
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
		return 350;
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
		double shown = (!isPlayerReady() && preview) ? 2.84 : lastReach;
		String text = shown >= 0.0 ? String.format(Locale.ROOT, "Reach: %.2f b", shown) : "Reach: --";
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
