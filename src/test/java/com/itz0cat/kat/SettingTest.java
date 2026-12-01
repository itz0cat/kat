package com.itz0cat.kat;

import com.google.gson.JsonParser;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.StringListSetting;
import com.itz0cat.kat.setting.StringSetting;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettingTest {
	@Test
	void numberSettingClampsAndSnapsToStep() {
		NumberSetting num = new NumberSetting("Scale", "test", 1.0, 0.5, 2.5, 0.5);
		num.set(1.74);
		assertEquals(1.5, num.get(), 1e-6);
		num.set(10.0);
		assertEquals(2.5, num.get(), 1e-6);
		num.set(-3.0);
		assertEquals(0.5, num.get(), 1e-6);
		num.set(Double.NaN);
		assertEquals(1.0, num.get(), 1e-6);
	}

	@Test
	void enumSettingCyclesAndSerializes() {
		EnumSetting<Category> setting = new EnumSetting<>("Cat", "desc", Category.HUD);
		setting.cycle();
		assertEquals(Category.MOVEMENT, setting.get());
		setting.fromJson(JsonParser.parseString("\"CHAT\""));
		assertEquals(Category.CHAT, setting.get());
		setting.fromJson(JsonParser.parseString("\"INVALID\""));
		assertEquals(Category.CHAT, setting.get());
	}

	@Test
	void colorSettingParsesHexAndClampsChannels() {
		ColorSetting color = new ColorSetting("Accent", "desc", 0xFF8A5CF6);
		assertEquals("#FF8A5CF6", color.toHex());
		color.setRgb(300, -10, 128);
		assertEquals(255, color.getRed());
		assertEquals(0, color.getGreen());
		assertEquals(128, color.getBlue());
		color.fromJson(JsonParser.parseString("\"#112233\""));
		assertEquals(0xFF112233, color.getArgb());
	}

	@Test
	void keybindAndStringListSerializeSafely() {
		KeybindSetting kb = new KeybindSetting("Bind", "desc", KeybindSetting.NONE);
		assertFalse(kb.isBound());
		assertEquals("None", kb.getKeyName());
		kb.set(344);
		assertTrue(kb.isBound());
		assertEquals("RShift", kb.getKeyName());
		kb.set(65);
		assertEquals("A", kb.getKeyName());

		StringListSetting list = new StringListSetting("Words", "desc", List.of("foo", "bar"));
		list.addEntry("baz");
		assertEquals(List.of("foo", "bar", "baz"), list.get());
		list.removeEntry(1);
		assertEquals(List.of("foo", "baz"), list.get());

		BoolSetting bool = new BoolSetting("Flag", "desc", false);
		bool.toggle();
		assertTrue(bool.isEnabled());

		StringSetting str = new StringSetting("Prefix", "desc", "abc", 4);
		str.set("abcdef");
		assertEquals("abcd", str.get());
	}
}
