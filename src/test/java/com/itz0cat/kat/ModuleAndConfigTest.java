package com.itz0cat.kat;

import com.itz0cat.kat.config.ConfigManager;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModuleAndConfigTest {
	private static class TestModule extends Module {
		final BoolSetting flag = bool("Flag", "A boolean flag", false);
		final NumberSetting amount = number("Amount", "A number", 5.0, 0.0, 10.0, 1.0);
		boolean throwOnTick;

		TestModule(String name, Category category, String desc) {
			super(name, desc, category);
		}

		@Override
		protected void onTick() {
			if (throwOnTick) {
				throw new IllegalStateException("boom");
			}
		}
	}

	@Test
	void throwingModuleDisablesOnlyItself() {
		HudManager hud = new HudManager();
		ModuleManager manager = new ModuleManager(hud);
		TestModule bad = new TestModule("Bad", Category.UTILITY, "throws");
		TestModule good = new TestModule("Good", Category.UTILITY, "works");
		bad.throwOnTick = true;
		manager.register(bad);
		manager.register(good);

		bad.setEnabled(true, false);
		good.setEnabled(true, false);

		bad.safeTick();
		good.safeTick();

		assertFalse(bad.isEnabled(), "Throwing module must be disabled");
		assertTrue(good.isEnabled(), "Sibling module must remain enabled");
	}

	@Test
	void configPersistsAndRecoversFromCorruption(@TempDir Path tempDir) throws Exception {
		HudManager hud = new HudManager();
		ModuleManager manager = new ModuleManager(hud);
		TestModule mod = new TestModule("Alpha", Category.MOVEMENT, "Smooth motion");
		manager.register(mod);

		ConfigManager cfg = new ConfigManager(tempDir, manager, hud);
		manager.setChangeHook(cfg::markDirty);

		mod.setEnabled(true, false);
		mod.setFavorite(true);
		mod.flag.set(true);
		mod.amount.set(8.0);
		cfg.setAccentColor(0xFF22AA88);
		cfg.save();

		// Reload into fresh manager
		HudManager hud2 = new HudManager();
		ModuleManager manager2 = new ModuleManager(hud2);
		TestModule mod2 = new TestModule("Alpha", Category.MOVEMENT, "Smooth motion");
		manager2.register(mod2);
		ConfigManager cfg2 = new ConfigManager(tempDir, manager2, hud2);
		cfg2.load();

		assertTrue(mod2.isEnabled());
		assertTrue(mod2.isFavorite());
		assertTrue(mod2.flag.isEnabled());
		assertEquals(8.0, mod2.amount.get(), 1e-6);
		assertEquals(0xFF22AA88, cfg2.getAccentColor());

		// Corrupt file must not crash
		Files.writeString(tempDir.resolve("kat.json"), "{ invalid json !!!", StandardCharsets.UTF_8);
		HudManager hud3 = new HudManager();
		ModuleManager manager3 = new ModuleManager(hud3);
		TestModule mod3 = new TestModule("Alpha", Category.MOVEMENT, "Smooth motion");
		manager3.register(mod3);
		ConfigManager cfg3 = new ConfigManager(tempDir, manager3, hud3);
		assertDoesNotThrow(cfg3::load);
		assertFalse(mod3.isEnabled());
	}

	@Test
	void profilesAndSearchWork(@TempDir Path tempDir) {
		HudManager hud = new HudManager();
		ModuleManager manager = new ModuleManager(hud);
		TestModule m1 = new TestModule("Coords", Category.HUD, "Shows XYZ coordinates");
		TestModule m2 = new TestModule("Zoom", Category.MOVEMENT, "Optifine style zoom");
		manager.register(m1);
		manager.register(m2);

		m1.setFavorite(true);
		assertEquals(List.of(m1), manager.search("xyz", null, false));
		assertEquals(List.of(m1), manager.search("", null, true));
		assertEquals(List.of(m2), manager.search("", Category.MOVEMENT, false));

		ConfigManager cfg = new ConfigManager(tempDir, manager, hud);
		m1.setEnabled(true, false);
		assertTrue(cfg.saveProfile("pvp"));
		m1.setEnabled(false, false);
		assertFalse(m1.isEnabled());
		assertTrue(cfg.loadProfile("pvp"));
		assertTrue(m1.isEnabled());
		cfg.setServerProfile("play.example.net", "pvp");
		assertEquals("pvp", cfg.getProfileForServer("play.example.net"));
		assertTrue(cfg.deleteProfile("pvp"));
		assertTrue(cfg.listProfiles().isEmpty());
	}
}
