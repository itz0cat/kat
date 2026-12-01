package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;

public class ClearWeatherTimeLockModule extends Module {
	private final BoolSetting clearWeather = bool("Clear Weather", "Visually hide rain and thunder client-side", true);
	private final BoolSetting lockTime = bool("Lock Time", "Visually lock time of day client-side", false);
	private final NumberSetting timeOfDay = number("Time of Day", "Client visual time (1000=day, 6000=noon, 18000=midnight)", 6000, 0, 24000, 500);

	public ClearWeatherTimeLockModule() {
		super("Weather/Time Lock", "Client-side visual clear weather and time-of-day lock", Category.WORLD);
	}

	public boolean shouldClearWeather() {
		return isEnabled() && clearWeather.isEnabled();
	}

	public boolean shouldLockTime() {
		return isEnabled() && lockTime.isEnabled();
	}

	public long getLockedTime() {
		return Math.round(timeOfDay.get());
	}
}
