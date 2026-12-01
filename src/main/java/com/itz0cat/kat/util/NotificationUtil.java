package com.itz0cat.kat.util;

import com.itz0cat.kat.KatClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.text.Text;

public final class NotificationUtil {
	public enum Kind {
		TOGGLE,
		WARNING,
		INFO,
		ERROR
	}

	private static volatile boolean enabled = true;
	private static volatile boolean showToggleToasts = false;
	private static volatile boolean showWarnings = true;
	private static volatile boolean showInfo = true;

	private NotificationUtil() {
	}

	public static void configure(boolean enabledFlag, boolean toggleToasts, boolean warnings, boolean info) {
		enabled = enabledFlag;
		showToggleToasts = toggleToasts;
		showWarnings = warnings;
		showInfo = info;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void notify(Kind kind, String title, String message) {
		if (!enabled && kind != Kind.ERROR) {
			return;
		}
		if (kind == Kind.TOGGLE && !showToggleToasts) {
			return;
		}
		if (kind == Kind.WARNING && !showWarnings) {
			return;
		}
		if (kind == Kind.INFO && !showInfo) {
			return;
		}
		showToast(kind == Kind.WARNING || kind == Kind.ERROR
			? SystemToast.Type.UNSECURE_SERVER_WARNING
			: SystemToast.Type.PERIODIC_NOTIFICATION, title, message);
	}

	public static void info(String title, String message) {
		notify(Kind.INFO, title, message);
	}

	public static void warn(String title, String message) {
		notify(Kind.WARNING, title, message);
	}

	public static void error(String title, String message) {
		notify(Kind.ERROR, title, message);
	}

	public static void showToast(SystemToast.Type type, String title, String message) {
		try {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client == null || client.getToastManager() == null) {
				return;
			}
			String safeTitle = title == null ? KatClient.MOD_NAME : title;
			String safeMsg = message == null ? "" : message;
			Runnable push = () -> {
				ToastManager manager = client.getToastManager();
				if (manager != null) {
					SystemToast.add(manager, type, Text.literal(safeTitle), Text.literal(safeMsg));
				}
			};
			if (client.isOnThread()) {
				push.run();
			} else {
				client.execute(push);
			}
		} catch (Throwable t) {
			KatClient.LOGGER.debug("Failed to display built-in toast: {}", t.getMessage());
		}
	}
}
