package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class StringSetting extends Setting<String> {
	private final int maxLength;

	public StringSetting(String name, String description, String defaultValue) {
		this(name, description, defaultValue, 256);
	}

	public StringSetting(String name, String description, String defaultValue, int maxLength) {
		super(name, description, defaultValue == null ? "" : defaultValue);
		this.maxLength = Math.max(1, maxLength);
		this.value = coerce(defaultValue);
	}

	public int getMaxLength() {
		return maxLength;
	}

	@Override
	protected String coerce(String candidate) {
		String s = candidate == null ? "" : candidate;
		if (s.length() > maxLength) {
			return s.substring(0, maxLength);
		}
		return s;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
			set(element.getAsString());
		}
	}
}
