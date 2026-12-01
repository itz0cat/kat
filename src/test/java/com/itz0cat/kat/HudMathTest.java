package com.itz0cat.kat;

import com.itz0cat.kat.module.hud.BiomeModule;
import com.itz0cat.kat.module.hud.ClockModule;
import com.itz0cat.kat.module.hud.CompassModule;
import com.itz0cat.kat.module.hud.CpsModule;
import com.itz0cat.kat.module.hud.PotionEffectsModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudMathTest {
	@Test
	void compassMapsYawToDirectionAndAxis() {
		assertEquals("S", CompassModule.directionFromYaw(0f));
		assertEquals("+Z", CompassModule.axisFromYaw(0f));
		assertEquals("W", CompassModule.directionFromYaw(90f));
		assertEquals("N", CompassModule.directionFromYaw(180f));
		assertEquals("-Z", CompassModule.axisFromYaw(180f));
		assertEquals("E", CompassModule.directionFromYaw(270f));
		assertEquals("NE", CompassModule.directionFromYaw(225f));
	}

	@Test
	void clockFormatsMinecraftTime() {
		assertEquals("06:00", ClockModule.formatMinecraftTime(0L, true));
		assertEquals("12:00", ClockModule.formatMinecraftTime(6000L, true));
		assertEquals("12:00 PM", ClockModule.formatMinecraftTime(6000L, false));
		assertEquals("18:00", ClockModule.formatMinecraftTime(12000L, true));
		assertEquals("6:00 PM", ClockModule.formatMinecraftTime(12000L, false));
	}

	@Test
	void biomeAndPotionFormatting() {
		assertEquals("Flower Forest", BiomeModule.formatBiomePath("flower_forest"));
		assertEquals("Plains", BiomeModule.formatBiomePath("plains"));
		assertEquals("", PotionEffectsModule.toRoman(1));
		assertEquals("II", PotionEffectsModule.toRoman(2));
		assertEquals("IV", PotionEffectsModule.toRoman(4));
	}

	@Test
	void cpsWindowTracksClicks() {
		CpsModule cps = new CpsModule();
		cps.recordLeftClick();
		cps.recordLeftClick();
		cps.recordRightClick();
		assertEquals(2, cps.getLeftCps());
		assertEquals(1, cps.getRightCps());
	}
}
