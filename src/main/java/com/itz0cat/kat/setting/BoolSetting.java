package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class BoolSetting extends Setting<Boolean> {
	public BoolSetting(String name, String description, boolean defaultValue) {
		super(name, description, defaultValue);
	}

	public boolean isEnabled() {
		return Boolean.TRUE.equals(get());
	}

	public void toggle() {
		set(!isEnabled());
	}

	@Override
	protected Boolean coerce(Boolean candidate) {
		return candidate == null ? getDefaultValue() : candidate;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(isEnabled());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
			set(element.getAsBoolean());
		}
	}
}
