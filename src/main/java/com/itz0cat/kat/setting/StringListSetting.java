package com.itz0cat.kat.setting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StringListSetting extends Setting<List<String>> {
	public StringListSetting(String name, String description, List<String> defaultValue) {
		super(name, description, defaultValue == null ? List.of() : List.copyOf(defaultValue));
	}

	public void addEntry(String entry) {
		if (entry == null || entry.isBlank()) {
			return;
		}
		List<String> updated = new ArrayList<>(get());
		updated.add(entry.trim());
		set(updated);
	}

	public void removeEntry(int index) {
		List<String> current = get();
		if (index < 0 || index >= current.size()) {
			return;
		}
		List<String> updated = new ArrayList<>(current);
		updated.remove(index);
		set(updated);
	}

	@Override
	protected List<String> coerce(List<String> candidate) {
		if (candidate == null) {
			return Collections.emptyList();
		}
		List<String> clean = new ArrayList<>(candidate.size());
		for (String item : candidate) {
			if (item != null && !item.isBlank()) {
				clean.add(item);
			}
		}
		return Collections.unmodifiableList(clean);
	}

	@Override
	public JsonElement toJson() {
		JsonArray array = new JsonArray();
		for (String item : get()) {
			array.add(new JsonPrimitive(item));
		}
		return array;
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonArray()) {
			List<String> loaded = new ArrayList<>();
			for (JsonElement child : element.getAsJsonArray()) {
				if (child != null && child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
					loaded.add(child.getAsString());
				}
			}
			set(loaded);
		}
	}
}
