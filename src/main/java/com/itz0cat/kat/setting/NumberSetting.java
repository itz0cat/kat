package com.itz0cat.kat.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Locale;

public class NumberSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;
	private final boolean integerOnly;

	public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
		this(name, description, defaultValue, min, max, step, step >= 1.0 && Math.floor(step) == step && Math.floor(min) == min);
	}

	public NumberSetting(String name, String description, double defaultValue, double min, double max, double step, boolean integerOnly) {
		super(name, description, defaultValue);
		this.min = Math.min(min, max);
		this.max = Math.max(min, max);
		this.step = step <= 0 ? 0.1 : step;
		this.integerOnly = integerOnly;
		this.value = coerce(defaultValue);
	}

	@Override
	protected Double coerce(Double candidate) {
		if (candidate == null || Double.isNaN(candidate) || Double.isInfinite(candidate)) {
			return getDefaultValue();
		}
		double clamped = Math.max(min, Math.min(max, candidate));
		if (step > 0) {
			double steps = Math.round((clamped - min) / step);
			clamped = min + steps * step;
			clamped = Math.max(min, Math.min(max, clamped));
		}
		if (integerOnly) {
			clamped = Math.round(clamped);
		} else {
			clamped = Math.round(clamped * 10000.0) / 10000.0;
		}
		return clamped;
	}

	public double getMin() {
		return min;
	}

	public double getMax() {
		return max;
	}

	public double getStep() {
		return step;
	}

	public boolean isIntegerOnly() {
		return integerOnly;
	}

	public int asInt() {
		return (int) Math.round(get());
	}

	public float asFloat() {
		return get().floatValue();
	}

	public double getProgress() {
		if (max <= min) {
			return 0.0;
		}
		return (get() - min) / (max - min);
	}

	public void setFromProgress(double progress) {
		double clamped = Math.max(0.0, Math.min(1.0, progress));
		set(min + clamped * (max - min));
	}

	public String formatValue() {
		if (integerOnly) {
			return Integer.toString(asInt());
		}
		if (step >= 0.1) {
			return String.format(Locale.ROOT, "%.1f", get());
		}
		return String.format(Locale.ROOT, "%.2f", get());
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement element) {
		if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
			set(element.getAsDouble());
		}
	}
}
