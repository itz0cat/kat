package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ChatTimestampsModule extends Module {
	private static final DateTimeFormatter FMT_24 = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter FMT_24_SEC = DateTimeFormatter.ofPattern("HH:mm:ss");
	private static final DateTimeFormatter FMT_12 = DateTimeFormatter.ofPattern("h:mm a", Locale.ROOT);

	private final BoolSetting twentyFourHour = bool("24h Format", "Use 24-hour time", true);
	private final BoolSetting showSeconds = bool("Show Seconds", "Include seconds in timestamp", false);

	public ChatTimestampsModule() {
		super("Chat Timestamps", "Prepends [HH:mm] timestamps to incoming chat messages", Category.CHAT);
	}

	public Text apply(Text message) {
		if (!isEnabled() || message == null) {
			return message;
		}
		LocalTime now = LocalTime.now();
		String stamp;
		if (!twentyFourHour.isEnabled()) {
			stamp = now.format(FMT_12);
		} else {
			stamp = now.format(showSeconds.isEnabled() ? FMT_24_SEC : FMT_24);
		}
		MutableText prefix = Text.literal("[" + stamp + "] ").formatted(Formatting.DARK_GRAY);
		return prefix.append(message);
	}
}
