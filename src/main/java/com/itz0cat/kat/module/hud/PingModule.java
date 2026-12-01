package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

public class PingModule extends HudModule {
	private final BoolSetting colorByPing = bool("Color By Ping", "Color green/yellow/red based on latency", true);

	public PingModule() {
		super("Ping", "Displays your current server latency in milliseconds", 6, 66);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		int ping = -1;
		if (isPlayerReady() && mc.getNetworkHandler() != null) {
			PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
			if (entry != null) {
				ping = entry.getLatency();
			}
		} else if (preview) {
			ping = 42;
		} else {
			return;
		}

		String text = ping >= 0 ? ("Ping: " + ping + " ms") : "Ping: --";
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		int padX = 4;
		int padY = 3;
		int boxW = mc.textRenderer.getWidth(text) + padX * 2;
		int boxH = mc.textRenderer.fontHeight + padY * 2;
		this.lastWidth = Math.max(20, boxW);
		this.lastHeight = Math.max(12, boxH);

		int col = textColor.getArgb();
		if (colorByPing.isEnabled() && ping >= 0) {
			if (ping < 60) {
				col = 0xFF4ADE80;
			} else if (ping < 130) {
				col = 0xFFFACC15;
			} else {
				col = 0xFFF87171;
			}
		}

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		context.drawText(mc.textRenderer, text, padX, padY, col, shadow.isEnabled());
		endScaled(context);
	}
}
