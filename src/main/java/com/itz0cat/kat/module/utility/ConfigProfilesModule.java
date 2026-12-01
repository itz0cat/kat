package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.StringSetting;
import net.minecraft.client.network.ServerInfo;

public class ConfigProfilesModule extends Module {
	private final StringSetting activeProfile = string("Profile Name", "Profile name used for save/load/bind", "default");
	private final BoolSetting autoLoadPerServer = bool("Auto-Load Per Server", "Automatically load bound profile when joining a server", true);

	public ConfigProfilesModule() {
		super("Config Profiles", "Manage named setting profiles and per-server auto-loading (/kat profile)", Category.UTILITY);
		setEnabled(true, false);
	}

	public String getActiveProfileName() {
		return activeProfile.get();
	}

	public boolean isAutoLoadPerServer() {
		return isEnabled() && autoLoadPerServer.isEnabled();
	}

	public void onServerJoin(ServerInfo server) {
		if (!isAutoLoadPerServer() || server == null || server.address == null) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		String profile = kat.getConfigManager().getProfileForServer(server.address);
		if (profile != null && !profile.isBlank()) {
			kat.getConfigManager().loadProfile(profile);
		}
	}
}
