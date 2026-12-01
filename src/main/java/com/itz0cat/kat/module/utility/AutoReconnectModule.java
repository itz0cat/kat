package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

public class AutoReconnectModule extends Module {
	private final NumberSetting delaySeconds = number("Delay (s)", "Countdown seconds before retrying connection", 5, 2, 30, 1);
	private final NumberSetting maxRetries = number("Max Retries", "Maximum consecutive reconnect attempts", 3, 1, 10, 1);

	private ServerInfo lastServerInfo;
	private long disconnectSeenMs;
	private int retriesDone;
	private boolean wasDisconnectedScreen;
	private boolean pausedForCurrentScreen;

	public AutoReconnectModule() {
		super("Auto Reconnect", "Automatically retries connecting after being disconnected", Category.UTILITY);
		setTickInMenus(true);
	}

	public void rememberServer(ServerInfo info) {
		if (info != null && info.address != null && !info.address.isBlank()) {
			this.lastServerInfo = info;
			this.retriesDone = 0;
		}
	}

	public void onSuccessfulJoin() {
		retriesDone = 0;
		wasDisconnectedScreen = false;
		pausedForCurrentScreen = false;
	}

	public void cancelCurrentAttempt() {
		pausedForCurrentScreen = true;
	}

	public int getRemainingSeconds() {
		if (!isEnabled() || pausedForCurrentScreen || !wasDisconnectedScreen || lastServerInfo == null) {
			return -1;
		}
		if (retriesDone >= maxRetries.asInt()) {
			return -1;
		}
		long elapsed = System.currentTimeMillis() - disconnectSeenMs;
		long target = delaySeconds.asInt() * 1000L;
		return (int) Math.max(0L, (target - elapsed + 999L) / 1000L);
	}

	@Override
	protected void onDisable() {
		wasDisconnectedScreen = false;
		pausedForCurrentScreen = false;
		retriesDone = 0;
	}

	@Override
	protected void onTick() {
		if (mc == null) {
			return;
		}
		if (mc.currentScreen instanceof DisconnectedScreen) {
			if (!wasDisconnectedScreen) {
				wasDisconnectedScreen = true;
				pausedForCurrentScreen = false;
				disconnectSeenMs = System.currentTimeMillis();
			}
			if (pausedForCurrentScreen || lastServerInfo == null || lastServerInfo.address == null) {
				return;
			}
			if (retriesDone >= maxRetries.asInt()) {
				return;
			}
			long elapsed = System.currentTimeMillis() - disconnectSeenMs;
			if (elapsed >= delaySeconds.asInt() * 1000L) {
				retriesDone++;
				wasDisconnectedScreen = false;
				ServerAddress addr = ServerAddress.parse(lastServerInfo.address);
				ConnectScreen.connect(new MultiplayerScreen(new TitleScreen()), mc, addr, lastServerInfo, false, null);
			}
		} else {
			wasDisconnectedScreen = false;
		}
	}
}
