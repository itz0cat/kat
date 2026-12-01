package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.StringListSetting;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;
import java.util.Locale;

public class MentionHighlightModule extends Module {
	private final BoolSetting matchSelf = bool("Match Own Name", "Highlight messages containing your username", true);
	private final BoolSetting playSound = bool("Play Ping Sound", "Play a gentle chime when mentioned", true);
	private final StringListSetting customWords = stringList("Custom Keywords", "Extra words that trigger highlight", List.of());

	public MentionHighlightModule() {
		super("Mention Highlight", "Highlights messages mentioning your name or keywords with a chime", Category.CHAT);
	}

	public Text process(Text message) {
		if (!isEnabled() || message == null) {
			return message;
		}
		String plain = message.getString();
		String selfName = (mc != null && mc.player != null) ? mc.player.getName().getString() : null;
		if (!shouldHighlight(plain, selfName, matchSelf.isEnabled(), customWords.get())) {
			return message;
		}
		if (playSound.isEnabled() && mc != null && mc.getSoundManager() != null) {
			mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.25f));
		}
		MutableText badge = Text.literal(">> ").formatted(Formatting.GOLD, Formatting.BOLD);
		MutableText colored = message.copy().formatted(Formatting.YELLOW);
		return badge.append(colored);
	}

	public static boolean shouldHighlight(String plain, String selfName, boolean checkSelf, List<String> keywords) {
		if (plain == null || plain.isEmpty()) {
			return false;
		}
		String lower = plain.toLowerCase(Locale.ROOT);
		if (checkSelf && selfName != null && !selfName.isBlank()) {
			if (lower.contains(selfName.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		if (keywords != null) {
			for (String word : keywords) {
				if (word != null && !word.isBlank() && lower.contains(word.trim().toLowerCase(Locale.ROOT))) {
					return true;
				}
			}
		}
		return false;
	}
}
