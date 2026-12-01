package com.itz0cat.kat;

import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.core.ModuleRegistry;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import com.itz0cat.kat.module.world.ClearWeatherTimeLockModule;
import com.itz0cat.kat.module.world.WaypointsModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Phase6LogicTest {
	@Test
	void registryContainsAllModulesAndDefaults() {
		HudManager hm = new HudManager();
		ModuleManager mm = new ModuleManager(hm);
		ModuleRegistry.registerAll(mm);

		assertTrue(mm.getModules().size() >= 64, "Expected at least 64 modules, got " + mm.getModules().size());

		PaymentToastModule pay = mm.get(PaymentToastModule.class);
		assertNotNull(pay);
		assertTrue(pay.isEnabled(), "Payment Toast must be enabled by default");
	}

	@Test
	void waypointsPersistAndFilterByWorldAndDimension(@TempDir Path tempDir) {
		WaypointsModule wp = new WaypointsModule();
		wp.setStoragePathForTest(tempDir.resolve("waypoints.json"));
		wp.addWaypoint("Home", 10, 64, -20, 0xFF8A5CF6, "global", "minecraft:overworld");
		wp.addWaypoint("Blaze", 100, 70, 50, 0xFFEF4444, "global", "minecraft:the_nether");

		WaypointsModule wpReload = new WaypointsModule();
		wpReload.setStoragePathForTest(tempDir.resolve("waypoints.json"));
		wpReload.loadWaypoints();

		assertEquals(1, wpReload.getVisibleWaypoints().size());
		assertEquals("Home", wpReload.getVisibleWaypoints().get(0).name());
		assertTrue(wpReload.removeWaypoint("Home"));
		assertTrue(wpReload.getVisibleWaypoints().isEmpty());
	}

	@Test
	void clearWeatherTimeLockModuleSettingsWork() {
		ClearWeatherTimeLockModule mod = new ClearWeatherTimeLockModule();
		assertFalse(mod.shouldClearWeather());
		mod.setEnabled(true, false);
		assertTrue(mod.shouldClearWeather());
		assertFalse(mod.shouldLockTime());
		assertEquals(6000L, mod.getLockedTime());
	}
}
