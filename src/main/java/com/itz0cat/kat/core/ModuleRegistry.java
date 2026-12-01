package com.itz0cat.kat.core;

import com.itz0cat.kat.module.hud.ArmorStatusModule;
import com.itz0cat.kat.module.hud.BiomeModule;
import com.itz0cat.kat.module.hud.ClockModule;
import com.itz0cat.kat.module.hud.CompassModule;
import com.itz0cat.kat.module.hud.CoordinatesModule;
import com.itz0cat.kat.module.hud.CpsModule;
import com.itz0cat.kat.module.hud.DayCounterModule;
import com.itz0cat.kat.module.hud.FpsModule;
import com.itz0cat.kat.module.hud.ItemCounterModule;
import com.itz0cat.kat.module.hud.KeystrokesModule;
import com.itz0cat.kat.module.hud.MemoryCpuModule;
import com.itz0cat.kat.module.hud.PingModule;
import com.itz0cat.kat.module.hud.PotionEffectsModule;
import com.itz0cat.kat.module.hud.ServerInfoModule;
import com.itz0cat.kat.module.hud.SpeedModule;
import com.itz0cat.kat.module.movement.AutoWalkModule;
import com.itz0cat.kat.module.movement.FreelookModule;
import com.itz0cat.kat.module.movement.FullbrightModule;
import com.itz0cat.kat.module.movement.NoHurtCamModule;
import com.itz0cat.kat.module.movement.NoViewBobModule;
import com.itz0cat.kat.module.movement.PerspectiveLockModule;
import com.itz0cat.kat.module.movement.ToggleSneakModule;
import com.itz0cat.kat.module.movement.ToggleSprintModule;
import com.itz0cat.kat.module.movement.ZoomModule;
import com.itz0cat.kat.module.utility.NotificationsModule;

public final class ModuleRegistry {
	private ModuleRegistry() {
	}

	public static void registerAll(ModuleManager manager) {
		// HUD (1-15)
		manager.register(new CoordinatesModule());
		manager.register(new FpsModule());
		manager.register(new PingModule());
		manager.register(new ArmorStatusModule());
		manager.register(new PotionEffectsModule());
		manager.register(new KeystrokesModule());
		manager.register(new CpsModule());
		manager.register(new CompassModule());
		manager.register(new ClockModule());
		manager.register(new BiomeModule());
		manager.register(new SpeedModule());
		manager.register(new ItemCounterModule());
		manager.register(new MemoryCpuModule());
		manager.register(new DayCounterModule());
		manager.register(new ServerInfoModule());

		// Movement (16-24)
		manager.register(new ToggleSprintModule());
		manager.register(new ToggleSneakModule());
		manager.register(new AutoWalkModule());
		manager.register(new ZoomModule());
		manager.register(new FreelookModule());
		manager.register(new PerspectiveLockModule());
		manager.register(new FullbrightModule());
		manager.register(new NoHurtCamModule());
		manager.register(new NoViewBobModule());

		// Utility
		manager.register(new NotificationsModule());
	}
}
