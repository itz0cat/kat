package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.List;
import java.util.Locale;

public class SpeedModule extends HudModule {
	private final BoolSetting includeVertical = bool("Include Y Axis", "Include vertical speed in blocks/sec", false);

	private double lastX;
	private double lastY;
	private double lastZ;
	private boolean hasLast;
	private double smoothedBps;

	public SpeedModule() {
		super("Speed", "Displays smoothed movement speed in blocks/second", 110, 96);
	}

	@Override
	protected void onDisable() {
		hasLast = false;
		smoothedBps = 0.0;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			hasLast = false;
			return;
		}
		double x = mc.player.getX();
		double y = mc.player.getY();
		double z = mc.player.getZ();
		if (hasLast) {
			double dx = x - lastX;
			double dy = includeVertical.isEnabled() ? (y - lastY) : 0.0;
			double dz = z - lastZ;
			double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
			double instantBps = dist * 20.0;
			smoothedBps = MathUtil.lerp(smoothedBps, instantBps, 0.25);
			if (smoothedBps < 0.02) {
				smoothedBps = 0.0;
			}
		}
		lastX = x;
		lastY = y;
		lastZ = z;
		hasLast = true;
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (!isPlayerReady() && !preview) {
			return;
		}
		double bps = isPlayerReady() ? smoothedBps : 5.6;
		drawTextBox(context, List.of(String.format(Locale.ROOT, "Speed: %.2f b/s", bps)));
	}
}
