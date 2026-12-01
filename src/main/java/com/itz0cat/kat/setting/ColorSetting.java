package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class ColorSetting extends Setting<Integer> {
	public ColorSetting(String name, String description, int defaultArgb) {
		super(name, description, defaultArgb);
	}

	public int getArgb() {
		return get();
	}

	public int getAlpha() {
		return (get() >>> 24) & 0xFF;
	}

	public int getRed() {
		return (get() >>> 16) & 0xFF;
	}

	public int getGreen() {
		return (get() >>> 8) & 0xFF;
	}

	public int getBlue() {
		return get() & 0xFF;
	}

	public void setRgba(int r, int g, int b, int a) {
		int cr = clampByte(r);
		int cg = clampByte(g);
		int cb = clampByte(b);
		int ca = clampByte(a);
		set((ca << 24) | (cr << 16) | (cg << 8) | cb);
	}

	public void setRgb(int r, int g, int b) {
		setRgba(r, g, b, getAlpha());
	}

	public int withAlpha(int alpha) {
		return (clampByte(alpha) << 24) | (get() & 0x00FFFFFF);
	}

	public String toHex() {
		return String.format(Locale.ROOT, "#%08X", get());
	}

	private static int clampByte(int v) {
		return Math.max(0, Math.min(255, v));
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(toHex());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element == null || !element.isJsonPrimitive()) {
			return;
		}
		if (element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsInt());
		} else if (element.getAsJsonPrimitive().isString()) {
			String raw = element.getAsString().trim();
			if (raw.startsWith("#")) {
				raw = raw.substring(1);
			}
			try {
				if (raw.length() == 6) {
					set((int) (0xFF000000L | Long.parseLong(raw, 16)));
				} else if (raw.length() == 8) {
					set((int) Long.parseLong(raw, 16));
				}
			} catch (NumberFormatException ignored) {
			}
		}
	}
}
