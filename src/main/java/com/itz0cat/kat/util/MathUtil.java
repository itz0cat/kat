package com.itz0cat.kat.util;

public final class MathUtil {
	private MathUtil() {
	}

	public static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	public static float clamp(float value, float min, float max) {
		return Math.max(min, Math.min(max, value));
	}

	public static double clamp(double value, double min, double max) {
		return Math.max(min, Math.min(max, value));
	}

	public static float lerp(float start, float end, float delta) {
		return start + (end - start) * clamp(delta, 0f, 1f);
	}

	public static double lerp(double start, double end, double delta) {
		return start + (end - start) * clamp(delta, 0.0, 1.0);
	}

	public static int snapToGrid(int value, int gridSize) {
		if (gridSize <= 1) {
			return value;
		}
		return Math.round((float) value / gridSize) * gridSize;
	}

	public static float wrapDegrees(float degrees) {
		float f = degrees % 360.0f;
		if (f >= 180.0f) {
			f -= 360.0f;
		}
		if (f < -180.0f) {
			f += 360.0f;
		}
		return f;
	}
}
