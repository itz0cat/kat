package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;

public class SmoothChatModule extends Module {
	private final NumberSetting speedMs = number("Duration (ms)", "Slide-in animation duration in milliseconds", 180, 60, 500, 20);

	public SmoothChatModule() {
		super("Smooth Chat", "Smoothly animates newly received chat messages sliding in", Category.CHAT);
		setEnabled(true, false);
	}

	public long getDurationMs() {
		return Math.round(speedMs.get());
	}
}
