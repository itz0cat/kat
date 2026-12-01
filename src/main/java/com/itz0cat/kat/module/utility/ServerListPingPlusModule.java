package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.mixin.MultiplayerScreenAccessor;
import com.itz0cat.kat.setting.NumberSetting;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;

public class ServerListPingPlusModule extends Module {
	private final NumberSetting intervalSeconds = number("Refresh Interval (s)", "Auto-refresh interval on the server list screen", 10, 5, 60, 5);

	private long lastRefreshMs;

	public ServerListPingPlusModule() {
		super("Server List Ping+", "Automatically refreshes ping and player counts on the server list", Category.UTILITY);
		setTickInMenus(true);
	}

	@Override
	protected void onTick() {
		if (mc == null || !(mc.currentScreen instanceof MultiplayerScreen mpScreen)) {
			lastRefreshMs = 0L;
			return;
		}
		long now = System.currentTimeMillis();
		if (lastRefreshMs == 0L) {
			lastRefreshMs = now;
			return;
		}
		if (now - lastRefreshMs >= intervalSeconds.asInt() * 1000L) {
			lastRefreshMs = now;
			((MultiplayerScreenAccessor) mpScreen).kat$refresh();
		}
	}
}
