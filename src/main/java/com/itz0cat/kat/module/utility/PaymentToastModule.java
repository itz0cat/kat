package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.StringSetting;
import net.minecraft.text.Text;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class PaymentToastModule extends Module {
	private static final Pattern DEFAULT_RECEIVE_PATTERN = Pattern.compile(
		"\\$([\\d,]+(?:\\.\\d+)?)\\s*([kKmMbB])?\\s+has been received from\\s+([A-Za-z0-9_.]+)"
	);
	private static final Pattern DEFAULT_SENT_PATTERN = Pattern.compile(
		"(?:You (?:paid|sent)|\\$([\\d,]+(?:\\.\\d+)?)\\s*([kKmMbB])?\\s+has been sent to)\\s*(?:([A-Za-z0-9_.]+)\\s+\\$([\\d,]+(?:\\.\\d+)?)\\s*([kKmMbB])?|([A-Za-z0-9_.]+))",
		Pattern.CASE_INSENSITIVE
	);
	private static final Pattern SIMPLE_SENT_PATTERN = Pattern.compile(
		"You paid\\s+([A-Za-z0-9_.]+)\\s+\\$([\\d,]+(?:\\.\\d+)?)\\s*([kKmMbB])?",
		Pattern.CASE_INSENSITIVE
	);

	private final BoolSetting sound = bool("Sound", "Play a soft chime when a payment toast appears", true);
	private final NumberSetting durationSeconds = number("Duration (s)", "Toast visible duration in seconds", 5.0, 2.0, 10.0, 0.5);
	private final NumberSetting minAmount = number("Min Amount", "Minimum payment amount to trigger a toast", 0.0, 0.0, 1000000.0, 100.0);
	private final BoolSetting showCommas = bool("Show Commas", "Format numbers with commas ($2,000)", true);
	private final BoolSetting sessionTotal = bool("Session Total", "Show running session total as a third line", true);
	private final BoolSetting showSentToast = bool("Payment Sent Toast", "Also show a toast for outgoing payments", true);
	private final StringSetting customRegex = string("Custom Regex", "Optional custom regex (group 1=amount, group 2=player)", "");

	private double todayTotal;
	private String lastRawMessage = "";
	private long lastMessageTimeMs;

	public PaymentToastModule() {
		super("Payment Toast", "Shows a custom emerald toast when you receive (or send) money in chat", Category.UTILITY);
		setEnabled(true, false);
		action("Test Payment Toast", "Trigger a $2,000 test toast from Steve", () -> triggerTestToast(2000.0, "Steve"));
	}

	public double getTodayTotal() {
		return todayTotal;
	}

	public void onIncomingMessage(Text message) {
		if (!isEnabled() || message == null) {
			return;
		}
		String plain = message.getString();
		if (plain == null || plain.isBlank()) {
			return;
		}

		long now = System.currentTimeMillis();
		if (plain.equals(lastRawMessage) && now - lastMessageTimeMs < 500L) {
			return;
		}
		lastRawMessage = plain;
		lastMessageTimeMs = now;

		ParsedPayment parsed = parseMessage(plain, customRegex.get(), showSentToast.isEnabled());
		if (parsed == null) {
			return;
		}
		if (parsed.amount() < minAmount.get()) {
			return;
		}

		if (mc == null) {
			return;
		}
		Runnable showTask = () -> {
			if (mc.getToastManager() == null) {
				return;
			}
			if (parsed.received()) {
				todayTotal += parsed.amount();
			}
			String amountText = formatMoney(parsed.amount(), showCommas.isEnabled());
			String totalText = sessionTotal.isEnabled() && parsed.received()
				? formatMoney(todayTotal, showCommas.isEnabled())
				: null;
			long durMs = Math.round(durationSeconds.get() * 1000.0);
			PaymentToast toast = new PaymentToast(
				parsed.received(),
				parsed.player(),
				amountText,
				totalText,
				durMs,
				sound.isEnabled(),
				mc.textRenderer
			);
			mc.getToastManager().add(toast);
		};
		if (mc.isOnThread()) {
			showTask.run();
		} else {
			mc.execute(showTask);
		}
	}

	public void triggerTestToast(double amount, String player) {
		if (mc == null || mc.getToastManager() == null) {
			return;
		}
		todayTotal += Math.max(0.0, amount);
		String amountText = formatMoney(amount, showCommas.isEnabled());
		String totalText = sessionTotal.isEnabled() ? formatMoney(todayTotal, showCommas.isEnabled()) : null;
		long durMs = Math.round(durationSeconds.get() * 1000.0);
		mc.getToastManager().add(new PaymentToast(
			true,
			player == null || player.isBlank() ? "Steve" : player,
			amountText,
			totalText,
			durMs,
			sound.isEnabled(),
			mc.textRenderer
		));
	}

	public record ParsedPayment(boolean received, double amount, String player) {
	}

	public static ParsedPayment parseMessage(String plain, String customRegexPattern, boolean allowSent) {
		if (plain == null || plain.isBlank()) {
			return null;
		}
		try {
			Matcher m = DEFAULT_RECEIVE_PATTERN.matcher(plain);
			if (m.find()) {
				double amt = parseAmount(m.group(1), m.group(2));
				if (amt >= 0) {
					return new ParsedPayment(true, amt, m.group(3));
				}
			}

			if (customRegexPattern != null && !customRegexPattern.isBlank()) {
				try {
					Matcher cm = Pattern.compile(customRegexPattern.trim()).matcher(plain);
					if (cm.find() && cm.groupCount() >= 2) {
						double amt = parseAmount(cm.group(1), null);
						String player = cm.group(2);
						if (amt >= 0 && player != null && !player.isBlank()) {
							return new ParsedPayment(true, amt, player);
						}
					}
				} catch (PatternSyntaxException ignored) {
				}
			}

			if (allowSent) {
				Matcher sm = SIMPLE_SENT_PATTERN.matcher(plain);
				if (sm.find()) {
					double amt = parseAmount(sm.group(2), sm.group(3));
					if (amt >= 0) {
						return new ParsedPayment(false, amt, sm.group(1));
					}
				}
			}
		} catch (Exception ignored) {
		}
		return null;
	}

	public static double parseAmount(String numberPart, String suffix) {
		if (numberPart == null || numberPart.isBlank()) {
			return -1.0;
		}
		String clean = numberPart.replace(",", "").trim();
		double base;
		try {
			base = Double.parseDouble(clean);
		} catch (NumberFormatException e) {
			return -1.0;
		}
		if (suffix != null && !suffix.isEmpty()) {
			char c = Character.toLowerCase(suffix.charAt(0));
			if (c == 'k') {
				base *= 1_000.0;
			} else if (c == 'm') {
				base *= 1_000_000.0;
			} else if (c == 'b') {
				base *= 1_000_000_000.0;
			}
		}
		return base;
	}

	public static String formatMoney(double amount, boolean withCommas) {
		String pattern = withCommas ? "#,##0.##" : "0.##";
		DecimalFormat df = new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ROOT));
		return "$" + df.format(amount);
	}
}
