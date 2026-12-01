package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.NotificationUtil;

public class NotificationsModule extends Module {
	private final BoolSetting toggleToasts = bool("Module Toggles", "Show a built-in toast when toggling modules", false);
	private final BoolSetting warnings = bool("Warnings", "Show warning toasts (durability, errors)", true);
	private final BoolSetting infoToasts = bool("Info Toasts", "Show info toasts (copied, profiles, waypoints)", true);

	public NotificationsModule() {
		super("Notifications", "Uses Minecraft's built-in toast notifications for Kat alerts", Category.UTILITY);
		setEnabled(true, false);
	}

	@Override
	protected void onEnable() {
		sync();
	}

	@Override
	protected void onDisable() {
		NotificationUtil.configure(false, false, false, false);
	}

	@Override
	protected void onTick() {
		sync();
	}

	@Override
	protected void notifyChange() {
		sync();
		super.notifyChange();
	}

	private void sync() {
		NotificationUtil.configure(isEnabled(), toggleToasts.isEnabled(), warnings.isEnabled(), infoToasts.isEnabled());
	}
}
