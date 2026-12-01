package com.itz0cat.kat.util;

public final class ColorUtil {
	private ColorUtil() {
	}

	public static int argb(int a, int r, int g, int b) {
		return (clampByte(a) << 24) | (clampByte(r) << 16) | (clampByte(g) << 8) | clampByte(b);
	}

	public static int rgb(int r, int g, int b) {
		return argb(255, r, g, b);
	}

	public static int withAlpha(int argb, int alpha) {
		return (clampByte(alpha) << 24) | (argb & 0x00FFFFFF);
	}

	public static int multiplyAlpha(int argb, float factor) {
		int a = (argb >>> 24) & 0xFF;
		return withAlpha(argb, Math.round(a * MathUtil.clamp(factor, 0f, 1f)));
	}

	public static int lerp(int fromArgb, int toArgb, float t) {
		float f = MathUtil.clamp(t, 0f, 1f);
		int a = Math.round(((fromArgb >>> 24) & 0xFF) + (((toArgb >>> 24) & 0xFF) - ((fromArgb >>> 24) & 0xFF)) * f);
		int r = Math.round(((fromArgb >>> 16) & 0xFF) + (((toArgb >>> 16) & 0xFF) - ((fromArgb >>> 16) & 0xFF)) * f);
		int g = Math.round(((fromArgb >>> 8) & 0xFF) + (((toArgb >>> 8) & 0xFF) - ((fromArgb >>> 8) & 0xFF)) * f);
		int b = Math.round((fromArgb & 0xFF) + ((toArgb & 0xFF) - (fromArgb & 0xFF)) * f);
		return argb(a, r, g, b);
	}

	public static int darken(int argb, float amount) {
		return lerp(argb, (argb & 0xFF000000), amount);
	}

	public static int brighten(int argb, float amount) {
		return lerp(argb, (argb & 0xFF000000) | 0x00FFFFFF, amount);
	}

	public static int clampByte(int v) {
		return Math.max(0, Math.min(255, v));
	}
}
