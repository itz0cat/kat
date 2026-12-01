package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;

public class LongerChatModule extends Module {
	private final NumberSetting maxLines = number("Max History", "Maximum stored chat lines", 1000, 100, 5000, 100);

	public LongerChatModule() {
		super("Longer Chat", "Increases the chat history limit from 100 up to 1000+ lines", Category.CHAT);
	}

	public int getMaxMessages() {
		return maxLines.asInt();
	}
}
