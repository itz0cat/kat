package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.NotificationUtil;

import java.io.File;
import java.util.Locale;

public class ScreenshotHelperModule extends Module {
	private final BoolSetting copyToClipboard = bool("Copy To Clipboard", "Copy screenshot image (desktop) or path to clipboard", true);
	private final BoolSetting hideOwnName = bool("Hide Own Name", "Mask your username in HUD/nametags for privacy", false);

	public ScreenshotHelperModule() {
		super("Screenshot Helper", "Copies new screenshots to clipboard when supported and optionally hides your name", Category.UTILITY);
	}

	public boolean shouldHideOwnName() {
		return isEnabled() && hideOwnName.isEnabled();
	}

	public void onScreenshotScheduled(File targetFile) {
		if (!isEnabled() || !copyToClipboard.isEnabled() || targetFile == null) {
			return;
		}
		Thread worker = new Thread(() -> {
			try {
				for (int i = 0; i < 20; i++) {
					if (targetFile.exists() && targetFile.length() > 0) {
						break;
					}
					Thread.sleep(100L);
				}
				if (!targetFile.exists()) {
					return;
				}
				boolean copiedImage = tryCopyImageToOsClipboard(targetFile);
				if (mc != null && mc.keyboard != null && !copiedImage) {
					mc.execute(() -> mc.keyboard.setClipboard(targetFile.getAbsolutePath()));
				}
				NotificationUtil.info("Screenshot", copiedImage ? "Image copied to clipboard" : "Saved: " + targetFile.getName());
			} catch (Throwable t) {
				KatClient.LOGGER.debug("Screenshot clipboard helper skipped: {}", t.getMessage());
			}
		}, "kat-screenshot-clipboard");
		worker.setDaemon(true);
		worker.start();
	}

	private static boolean tryCopyImageToOsClipboard(File file) {
		String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
		String path = file.getAbsolutePath();
		try {
			if (os.contains("win")) {
				String escaped = path.replace("'", "''");
				String ps = "Add-Type -AssemblyName System.Windows.Forms; "
					+ "Add-Type -AssemblyName System.Drawing; "
					+ "[System.Windows.Forms.Clipboard]::SetImage([System.Drawing.Image]::FromFile('" + escaped + "'))";
				Process p = new ProcessBuilder("powershell", "-NoProfile", "-Command", ps).start();
				return p.waitFor() == 0;
			}
			if (os.contains("mac")) {
				String escaped = path.replace("\"", "\\\"");
				Process p = new ProcessBuilder("osascript", "-e", "set the clipboard to (read (POSIX file \"" + escaped + "\") as «class PNGf»)").start();
				return p.waitFor() == 0;
			}
			if (os.contains("linux") && !isAndroid()) {
				Process p = new ProcessBuilder("xclip", "-selection", "clipboard", "-t", "image/png", "-i", path).start();
				return p.waitFor() == 0;
			}
		} catch (Throwable ignored) {
		}
		return false;
	}

	private static boolean isAndroid() {
		String runtime = System.getProperty("java.vm.name", "").toLowerCase(Locale.ROOT);
		String vendor = System.getProperty("java.vendor", "").toLowerCase(Locale.ROOT);
		return runtime.contains("dalvik") || runtime.contains("art") || vendor.contains("android")
			|| System.getenv("ANDROID_ROOT") != null;
	}
}
