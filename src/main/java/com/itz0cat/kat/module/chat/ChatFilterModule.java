package com.itz0cat.kat.module.chat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.StringListSetting;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class ChatFilterModule extends Module {
	private final StringListSetting rules = stringList(
		"Filter Rules",
		"Words or /regex/ patterns to hide from chat",
		List.of()
	);
	private final BoolSetting caseSensitive = bool("Case Sensitive", "Match case for plain word rules", false);

	public ChatFilterModule() {
		super("Chat Filter", "Hides chat messages matching configured words or /regex/ patterns", Category.CHAT);
	}

	public boolean shouldHide(String plainMessage) {
		if (!isEnabled() || plainMessage == null || plainMessage.isEmpty()) {
			return false;
		}
		return matchesAny(plainMessage, rules.get(), caseSensitive.isEnabled());
	}

	public static boolean matchesAny(String message, List<String> rules, boolean caseSensitive) {
		if (message == null || rules == null || rules.isEmpty()) {
			return false;
		}
		String lower = caseSensitive ? message : message.toLowerCase(Locale.ROOT);
		for (String rule : rules) {
			if (rule == null || rule.isBlank()) {
				continue;
			}
			String trimmed = rule.trim();
			if (trimmed.length() >= 2 && trimmed.startsWith("/") && trimmed.endsWith("/")) {
				String regex = trimmed.substring(1, trimmed.length() - 1);
				try {
					int flags = caseSensitive ? 0 : Pattern.CASE_INSENSITIVE;
					if (Pattern.compile(regex, flags).matcher(message).find()) {
						return true;
					}
				} catch (PatternSyntaxException ignored) {
				}
			} else {
				String needle = caseSensitive ? trimmed : trimmed.toLowerCase(Locale.ROOT);
				if (lower.contains(needle)) {
					return true;
				}
			}
		}
		return false;
	}
}
