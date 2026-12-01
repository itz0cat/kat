package com.itz0cat.kat.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class ChatUtil {
	private ChatUtil() {
	}

	public static void info(String message) {
		sendClientMessage(message, Formatting.GRAY);
	}

	public static void warn(String message) {
		sendClientMessage(message, Formatting.YELLOW);
	}

	public static void error(String message) {
		sendClientMessage(message, Formatting.RED);
	}

	public static void sendClientMessage(String message, Formatting bodyColor) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.inGameHud == null || client.inGameHud.getChatHud() == null) {
			return;
		}
		MutableText prefix = Text.literal("[Kat] ").formatted(Formatting.LIGHT_PURPLE, Formatting.BOLD);
		MutableText body = Text.literal(message == null ? "" : message).formatted(bodyColor == null ? Formatting.WHITE : bodyColor);
		Text full = prefix.append(body);
		if (client.isOnThread()) {
			client.inGameHud.getChatHud().addMessage(full);
		} else {
			client.execute(() -> {
				if (client.inGameHud != null && client.inGameHud.getChatHud() != null) {
					client.inGameHud.getChatHud().addMessage(full);
				}
			});
		}
	}

	public static String extractLineText(List<ChatHudLine.Visible> visible, int lineIdx) {
		if (visible == null || lineIdx < 0 || lineIdx >= visible.size()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		visible.get(lineIdx).content().accept((index, style, codePoint) -> {
			sb.appendCodePoint(codePoint);
			return true;
		});
		return sb.toString().trim();
	}
}
