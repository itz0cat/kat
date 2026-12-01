package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Map;

public class KeybindSetting extends Setting<Integer> {
	public static final int NONE = -1;

	private static final Map<Integer, String> SPECIAL_KEY_NAMES = Map.ofEntries(
		Map.entry(-1, "None"),
		Map.entry(32, "Space"),
		Map.entry(39, "'"),
		Map.entry(44, ","),
		Map.entry(45, "-"),
		Map.entry(46, "."),
		Map.entry(47, "/"),
		Map.entry(59, ";"),
		Map.entry(61, "="),
		Map.entry(91, "["),
		Map.entry(92, "\\"),
		Map.entry(93, "]"),
		Map.entry(96, "`"),
		Map.entry(256, "Esc"),
		Map.entry(257, "Enter"),
		Map.entry(258, "Tab"),
		Map.entry(259, "Backspace"),
		Map.entry(260, "Insert"),
		Map.entry(261, "Delete"),
		Map.entry(262, "Right"),
		Map.entry(263, "Left"),
		Map.entry(264, "Down"),
		Map.entry(265, "Up"),
		Map.entry(266, "Page Up"),
		Map.entry(267, "Page Down"),
		Map.entry(268, "Home"),
		Map.entry(269, "End"),
		Map.entry(280, "Caps Lock"),
		Map.entry(284, "Pause"),
		Map.entry(340, "LShift"),
		Map.entry(341, "LCtrl"),
		Map.entry(342, "LAlt"),
		Map.entry(344, "RShift"),
		Map.entry(345, "RCtrl"),
		Map.entry(346, "RAlt")
	);

	public KeybindSetting(String name, String description, int defaultKeyCode) {
		super(name, description, defaultKeyCode);
	}

	public boolean isBound() {
		return get() != null && get() != NONE;
	}

	public void clear() {
		set(NONE);
	}

	public String getKeyName() {
		int code = get() == null ? NONE : get();
		if (code == NONE) {
			return "None";
		}
		String special = SPECIAL_KEY_NAMES.get(code);
		if (special != null) {
			return special;
		}
		if ((code >= 48 && code <= 57) || (code >= 65 && code <= 90)) {
			return String.valueOf((char) code);
		}
		if (code >= 290 && code <= 314) {
			return "F" + (code - 289);
		}
		if (code >= 320 && code <= 329) {
			return "KP" + (code - 320);
		}
		return "Key " + code;
	}

	@Override
	protected Integer coerce(Integer candidate) {
		if (candidate == null || candidate < NONE) {
			return NONE;
		}
		return candidate;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsInt());
		}
	}
}
