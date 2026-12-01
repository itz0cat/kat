package com.itz0cat.kat;

import com.itz0cat.kat.config.ConfigManager;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.core.ModuleRegistry;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import com.itz0cat.kat.module.world.ClearWeatherTimeLockModule;
import com.itz0cat.kat.module.world.ParticleLimiterModule;
import com.itz0cat.kat.module.world.WaypointsModule;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class Phase6LogicTest {
	@BeforeAll
	static void bootstrapMinecraft() {
		SharedConstants.createGameVersion();
		Bootstrap.initialize();
	}

	@Test
	void allRegisteredModulesHaveUniqueNamesAndSafeLifecycle(@TempDir Path tempDir) {
		HudManager hm = new HudManager();
		ModuleManager mm = new ModuleManager(hm);
		ModuleRegistry.registerAll(mm);

		assertTrue(mm.getModules().size() >= 64, "Expected >= 64 modules, got " + mm.getModules().size());

		Set<String> names = new HashSet<>();
		for (Module m : mm.getModules()) {
			assertNotNull(m.getName());
			assertFalse(m.getName().isBlank());
			assertFalse(m.getDescription().isBlank(), m.getName() + " missing description");
			assertNotNull(m.getCategory());
			assertTrue(names.add(m.getName().toLowerCase()), "Duplicate module name: " + m.getName());

			// Verify toggling & safeTick do not throw when MinecraftClient is null (headless safety)
			assertDoesNotThrow(() -> m.setEnabled(true, false), "Enable failed for " + m.getName());
			assertDoesNotThrow(m::safeTick, "safeTick failed for " + m.getName());
			assertDoesNotThrow(() -> m.setEnabled(false, false), "Disable failed for " + m.getName());
		}

		// Re-register fresh to verify default enabled states and full config roundtrip
		HudManager hm2 = new HudManager();
		ModuleManager mm2 = new ModuleManager(hm2);
		ModuleRegistry.registerAll(mm2);

		PaymentToastModule pay = mm2.get(PaymentToastModule.class);
		assertNotNull(pay);
		assertTrue(pay.isEnabled(), "Payment Toast must be enabled by default");

		ConfigManager cfg = new ConfigManager(tempDir, mm2, hm2);
		cfg.save();
		assertDoesNotThrow(cfg::load);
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
	void clearWeatherAndParticleLimiterLogic() {
		ClearWeatherTimeLockModule mod = new ClearWeatherTimeLockModule();
		assertFalse(mod.shouldClearWeather());
		mod.setEnabled(true, false);
		assertTrue(mod.shouldClearWeather());
		assertFalse(mod.shouldLockTime());
		assertEquals(6000L, mod.getLockedTime());

		ParticleLimiterModule pl = new ParticleLimiterModule();
		pl.setEnabled(true, false);
		assertFalse(pl.shouldBlockParticle(null, 100));
		assertTrue(pl.shouldBlockParticle(null, 500));
	}
}
