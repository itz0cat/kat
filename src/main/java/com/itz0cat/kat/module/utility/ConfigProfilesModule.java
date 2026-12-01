package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.StringSetting;
import com.itz0cat.kat.util.NotificationUtil;
import net.minecraft.client.network.ServerInfo;

public class ConfigProfilesModule extends Module {
	private final StringSetting activeProfile = string("Profile Name", "Profile name used for save/load/bind", "default");
	private final BoolSetting autoLoadPerServer = bool("Auto-Load Per Server", "Automatically load bound profile when joining a server", true);

	public ConfigProfilesModule() {
		super("Config Profiles", "Manage named setting profiles and per-server auto-loading (/kat profile)", Category.UTILITY);
		setEnabled(true, false);
		action("Save Profile", "Save current settings to Profile Name", () -> {
			KatClient kat = KatClient.getInstance();
			if (kat != null && kat.getConfigManager().saveProfile(activeProfile.get())) {
				NotificationUtil.info("Profile Saved", activeProfile.get());
			}
		});
		action("Load Profile", "Load settings from Profile Name", () -> {
			KatClient kat = KatClient.getInstance();
			if (kat != null && kat.getConfigManager().loadProfile(activeProfile.get())) {
				NotificationUtil.info("Profile Loaded", activeProfile.get());
			}
		});
		action("Bind Current Server", "Auto-load Profile Name on this server", () -> {
			KatClient kat = KatClient.getInstance();
			ServerInfo info = mc != null ? mc.getCurrentServerEntry() : null;
			if (kat != null && info != null && info.address != null) {
				kat.getConfigManager().setServerProfile(info.address, activeProfile.get());
				NotificationUtil.info("Profile Bound", info.address + " -> " + activeProfile.get());
			}
		});
		action("Delete Profile", "Delete Profile Name", () -> {
			KatClient kat = KatClient.getInstance();
			if (kat != null && kat.getConfigManager().deleteProfile(activeProfile.get())) {
				NotificationUtil.info("Profile Deleted", activeProfile.get());
			}
		});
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
