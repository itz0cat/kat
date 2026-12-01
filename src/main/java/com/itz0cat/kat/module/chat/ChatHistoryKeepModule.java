package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import net.minecraft.client.gui.hud.ChatHud;

public class ChatHistoryKeepModule extends Module {
	private ChatHud.ChatState savedState;

	public ChatHistoryKeepModule() {
		super("Chat History Keep", "Preserves your chat history across server disconnects and reconnects", Category.CHAT);
	}

	public void saveCurrentHistory() {
		if (!isEnabled() || mc == null || mc.inGameHud == null || mc.inGameHud.getChatHud() == null) {
			return;
		}
		savedState = mc.inGameHud.getChatHud().toChatState();
	}

	public void restoreHistory() {
		if (!isEnabled() || savedState == null || mc == null || mc.inGameHud == null || mc.inGameHud.getChatHud() == null) {
			return;
		}
		mc.inGameHud.getChatHud().restoreChatState(savedState);
	}
}
