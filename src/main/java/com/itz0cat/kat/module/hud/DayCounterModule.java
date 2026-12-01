package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.List;

public class DayCounterModule extends HudModule {
	private final BoolSetting oneBased = bool("Start At Day 1", "Count starting from Day 1 instead of Day 0", false);

	public DayCounterModule() {
		super("Day Counter", "Displays current world day (timeOfDay / 24000)", 110, 172);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		long day = 0L;
		if (isPlayerReady()) {
			day = mc.world.getTimeOfDay() / 24000L;
		} else if (!preview) {
			return;
		} else {
			day = 12L;
		}
		if (oneBased.isEnabled()) {
			day += 1L;
		}
		drawTextBox(context, List.of("Day: " + day));
	}
}
