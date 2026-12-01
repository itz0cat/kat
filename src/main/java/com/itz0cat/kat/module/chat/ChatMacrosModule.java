package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.StringListSetting;
import com.itz0cat.kat.util.ChatUtil;
import net.minecraft.client.util.InputUtil;

import java.util.List;

public class ChatMacrosModule extends Module {
	private final StringListSetting macros = stringList(
		"Macros",
		"Messages or /commands to send (first entry fires on macro key)",
		List.of("/spawn")
	);
	private final KeybindSetting fireKey = addSetting(new KeybindSetting("Macro Key", "Key to trigger macro #1", KeybindSetting.NONE));
	private final NumberSetting activeSlot = number("Active Index", "1-based index of the macro triggered by key", 1, 1, 10, 1);
	private final NumberSetting cooldownSeconds = number("Cooldown (s)", "Minimum seconds between macro sends", 2.0, 1.0, 10.0, 0.5);

	private long lastSentMs;
	private boolean prevDown;

	public ChatMacrosModule() {
		super("Chat Macros", "Send configured chat messages or commands with spam-safe cooldown", Category.CHAT);
		action("Send Macro Now", "Tap to send active macro immediately (touch-friendly)", () -> triggerMacro(activeSlot.asInt() - 1));
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.getWindow() == null || mc.currentScreen != null) {
			prevDown = false;
			return;
		}
		boolean down = fireKey.isBound() && InputUtil.isKeyPressed(mc.getWindow(), fireKey.get());
		if (down && !prevDown) {
			triggerMacro(activeSlot.asInt() - 1);
		}
		prevDown = down;
	}

	public void triggerMacro(int index) {
		if (!isEnabled() || !isPlayerReady() || mc.getNetworkHandler() == null) {
			return;
		}
		List<String> list = macros.get();
		if (index < 0 || index >= list.size()) {
			ChatUtil.warn("No macro configured at slot #" + (index + 1));
			return;
		}
		long now = System.currentTimeMillis();
		long minCd = (long) (cooldownSeconds.get() * 1000.0);
		if (now - lastSentMs < minCd) {
			return;
		}
		String msg = list.get(index).trim();
		if (msg.isEmpty()) {
			return;
		}
		lastSentMs = now;
		if (msg.startsWith("/")) {
			mc.getNetworkHandler().sendChatCommand(msg.substring(1));
		} else {
			mc.getNetworkHandler().sendChatMessage(msg);
		}
	}
}
