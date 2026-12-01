package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.List;

public class ServerInfoModule extends HudModule {
	private final BoolSetting showPlayerCount = bool("Online Count", "Show online player count from tab list", true);

	public ServerInfoModule() {
		super("Server Info", "Displays server address and online player count", 110, 192);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (!isPlayerReady() && !preview) {
			return;
		}
		String address = "Singleplayer";
		int count = 1;
		if (mc != null) {
			ServerInfo info = mc.getCurrentServerEntry();
			if (info != null && info.address != null && !info.address.isBlank()) {
				address = info.address;
			} else if (preview && !isPlayerReady()) {
				address = "play.example.net";
				count = 24;
			}
			if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getPlayerList() != null) {
				count = mc.getNetworkHandler().getPlayerList().size();
			}
		}

		List<String> lines = new ArrayList<>();
		lines.add("Server: " + address);
		if (showPlayerCount.isEnabled()) {
			lines.add("Players: " + count);
		}
		drawTextBox(context, lines);
	}
}
