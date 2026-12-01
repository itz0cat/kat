package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class EnumSetting<E extends Enum<E>> extends Setting<E> {
	private final E[] values;

	public EnumSetting(String name, String description, E defaultValue) {
		super(name, description, defaultValue);
		this.values = defaultValue.getDeclaringClass().getEnumConstants();
	}

	public E[] getValues() {
		return values;
	}

	public void cycle() {
		E current = get();
		int idx = 0;
		for (int i = 0; i < values.length; i++) {
			if (values[i] == current) {
				idx = (i + 1) % values.length;
				break;
			}
		}
		set(values[idx]);
	}

	public void setByName(String name) {
		if (name == null) {
			return;
		}
		for (E constant : values) {
			if (constant.name().equalsIgnoreCase(name)) {
				set(constant);
				return;
			}
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
			setByName(element.getAsString());
		}
	}
}
