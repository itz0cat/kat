package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;

public class CompactChatModule extends Module {
	private String lastMessage = "";
	private int repeatCount = 1;

	public CompactChatModule() {
		super("Compact Chat", "Merges consecutive identical chat messages with (xN)", Category.CHAT);
	}

	@Override
	protected void onDisable() {
		reset();
	}

	public void reset() {
		lastMessage = "";
		repeatCount = 1;
	}

	public boolean isConsecutiveDuplicate(String plainText) {
		if (!isEnabled() || plainText == null || plainText.isBlank()) {
			return false;
		}
		if (plainText.equals(lastMessage)) {
			repeatCount++;
			return true;
		}
		lastMessage = plainText;
		repeatCount = 1;
		return false;
	}

	public int getRepeatCount() {
		return repeatCount;
	}
}
