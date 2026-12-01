package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class FpsModule extends HudModule {
	private final BoolSetting showMinAvg = bool("Min/Avg (5s)", "Show 5-second minimum and average FPS", false);

	private record Sample(long timeMs, int fps) {
	}

	private final Deque<Sample> samples = new ArrayDeque<>();
	private long lastSampleMs;

	public FpsModule() {
		super("FPS", "Displays current FPS with optional 5-second min and average", 6, 44);
	}

	@Override
	protected void onTick() {
		if (mc == null) {
			return;
		}
		long now = System.currentTimeMillis();
		if (now - lastSampleMs >= 200L) {
			lastSampleMs = now;
			samples.addLast(new Sample(now, mc.getCurrentFps()));
			while (!samples.isEmpty() && now - samples.peekFirst().timeMs() > 5000L) {
				samples.removeFirst();
			}
		}
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		int fps = mc != null ? mc.getCurrentFps() : 60;
		List<String> lines = new ArrayList<>();
		lines.add("FPS: " + fps);
		if (showMinAvg.isEnabled()) {
			int min = fps;
			long sum = 0;
			int count = 0;
			for (Sample s : samples) {
				if (s.fps() < min) {
					min = s.fps();
				}
				sum += s.fps();
				count++;
			}
			int avg = count > 0 ? (int) (sum / count) : fps;
			lines.add("Min: " + min + " | Avg: " + avg);
		}
		drawTextBox(context, lines);
	}
}
