package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.List;
import java.util.Locale;

public class CompassModule extends HudModule {
	private final BoolSetting showAxis = bool("Show Axis", "Show coordinate axis (+X / -Z)", true);
	private final BoolSetting showDegrees = bool("Show Degrees", "Show numeric yaw degrees", false);

	public CompassModule() {
		super("Compass", "Displays facing direction (N/NE/E...) and coordinate axis", 110, 26);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		float yaw = 0f;
		if (isPlayerReady()) {
			yaw = mc.player.getYaw();
		} else if (!preview) {
			return;
		}
		float wrapped = ((yaw % 360f) + 360f) % 360f;
		String dir = directionFromYaw(wrapped);
		String axis = axisFromYaw(wrapped);

		StringBuilder sb = new StringBuilder("Facing: ").append(dir);
		if (showAxis.isEnabled()) {
			sb.append(" (").append(axis).append(")");
		}
		if (showDegrees.isEnabled()) {
			sb.append(String.format(Locale.ROOT, " %.0f", MathUtil.wrapDegrees(yaw)));
		}
		drawTextBox(context, List.of(sb.toString()));
	}

	public static String directionFromYaw(float yaw360) {
		float norm = ((yaw360 % 360f) + 360f) % 360f;
		// Minecraft yaw: 0=South(+Z), 90=West(-X), 180=North(-Z), 270=East(+X)
		String[] dirs = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		int idx = Math.round(norm / 45.0f) % 8;
		return dirs[idx];
	}

	public static String axisFromYaw(float yaw360) {
		float norm = ((yaw360 % 360f) + 360f) % 360f;
		String[] axes = {"+Z", "-X/+Z", "-X", "-X/-Z", "-Z", "+X/-Z", "+X", "+X/+Z"};
		int idx = Math.round(norm / 45.0f) % 8;
		return axes[idx];
	}
}
