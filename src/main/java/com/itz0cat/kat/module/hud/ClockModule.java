package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClockModule extends HudModule {
	private static final DateTimeFormatter FMT_24 = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter FMT_12 = DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT);

	private final BoolSetting twentyFourHour = bool("24h Format", "Use 24-hour clock format", true);
	private final BoolSetting showRealTime = bool("Real Time", "Display real-world local time", true);
	private final BoolSetting showGameTime = bool("In-Game Time", "Display Minecraft world time", true);

	public ClockModule() {
		super("Clock", "Displays real-world time and/or in-game time", 110, 46);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		List<String> lines = new ArrayList<>();
		if (showRealTime.isEnabled()) {
			LocalTime now = LocalTime.now();
			lines.add("Time: " + now.format(twentyFourHour.isEnabled() ? FMT_24 : FMT_12));
		}
		if (showGameTime.isEnabled()) {
			long tod = isPlayerReady() ? mc.world.getTimeOfDay() : (preview ? 6000L : -1L);
			if (tod >= 0) {
				lines.add("World: " + formatMinecraftTime(tod, twentyFourHour.isEnabled()));
			}
		}
		if (lines.isEmpty() && preview) {
			lines.add("Time: 12:00");
		}
		drawTextBox(context, lines);
	}

	public static String formatMinecraftTime(long timeOfDay, boolean use24h) {
		long ticks = ((timeOfDay % 24000L) + 24000L) % 24000L;
		int totalMinutes = (int) ((ticks * 60L) / 1000L);
		int hour = (6 + totalMinutes / 60) % 24;
		int min = totalMinutes % 60;
		if (use24h) {
			return String.format(Locale.ROOT, "%02d:%02d", hour, min);
		}
		String suffix = hour >= 12 ? "PM" : "AM";
		int h12 = hour % 12;
		if (h12 == 0) {
			h12 = 12;
		}
		return String.format(Locale.ROOT, "%d:%02d %s", h12, min, suffix);
	}
}
