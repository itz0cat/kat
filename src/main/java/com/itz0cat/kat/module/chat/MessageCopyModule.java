package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.util.NotificationUtil;

public class MessageCopyModule extends Module {
	public MessageCopyModule() {
		super("Message Copy", "Tap or click any chat message line to copy it to your clipboard", Category.CHAT);
	}

	public void copyText(String text) {
		if (!isEnabled() || mc == null || mc.keyboard == null || text == null || text.isBlank()) {
			return;
		}
		mc.keyboard.setClipboard(text);
		NotificationUtil.info("Copied", text.length() > 42 ? text.substring(0, 42) + "..." : text);
	}
}
