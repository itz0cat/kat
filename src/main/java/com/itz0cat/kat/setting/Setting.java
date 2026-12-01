package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
	private final String name;
	private final String description;
	private final T defaultValue;
	protected T value;
	private BooleanSupplier visibility = () -> true;
	private Runnable onChange;

	protected Setting(String name, String description, T defaultValue) {
		this.name = Objects.requireNonNull(name, "name");
		this.description = description == null ? "" : description;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public T getDefaultValue() {
		return defaultValue;
	}

	public T get() {
		return value;
	}

	public void set(T newValue) {
		T coerced = coerce(newValue);
		if (!Objects.equals(this.value, coerced)) {
			this.value = coerced;
			notifyChanged();
		}
	}

	protected T coerce(T candidate) {
		return candidate == null ? defaultValue : candidate;
	}

	public void reset() {
		set(defaultValue);
	}

	public Setting<T> visibleWhen(BooleanSupplier supplier) {
		this.visibility = supplier != null ? supplier : () -> true;
		return this;
	}

	public boolean isVisible() {
		try {
			return visibility.getAsBoolean();
		} catch (Throwable ignored) {
			return true;
		}
	}

	public void setOnChange(Runnable onChange) {
		this.onChange = onChange;
	}

	protected void notifyChanged() {
		if (onChange != null) {
			onChange.run();
		}
	}

	public abstract JsonElement toJson();

	public abstract void fromJson(JsonElement element);
}
