package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

public class LowHealthAlertModule extends Module {
	private final NumberSetting heartThreshold = number("Heart Threshold", "Alert when health drops at or below X hearts", 3.5, 1.0, 9.0, 0.5);
	private final BoolSetting soundAlert = bool("Play Sound", "Play a warning heartbeat sound", true);

	private long lastSoundMs;

	public LowHealthAlertModule() {
		super("Low Health Alert", "Pulses a red edge vignette and optional sound when HP is low", Category.COMBAT_QOL);
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.player.isCreative() || mc.player.isSpectator()) {
			return;
		}
		float hp = mc.player.getHealth();
		if (hp > 0f && hp <= heartThreshold.get() * 2.0) {
			long now = System.currentTimeMillis();
			if (soundAlert.isEnabled() && now - lastSoundMs >= 1600L && mc.getSoundManager() != null) {
				lastSoundMs = now;
				mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), 0.6f));
			}
		}
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		if (!isPlayerReady() || mc.player.isCreative() || mc.player.isSpectator()) {
			return;
		}
		float hp = mc.player.getHealth();
		double thresholdHp = heartThreshold.get() * 2.0;
		if (hp <= 0f || hp > thresholdHp) {
			return;
		}
		double pulse = 0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 180.0);
		int edgeAlpha = (int) Math.round(45 + 75 * pulse);
		int red = ColorUtil.argb(edgeAlpha, 220, 30, 30);
		int clear = ColorUtil.argb(0, 220, 30, 30);

		int w = context.getScaledWindowWidth();
		int h = context.getScaledWindowHeight();
		int band = 26;
		context.fillGradient(0, 0, w, band, red, clear);
		context.fillGradient(0, h - band, w, h, clear, red);
		// Side bars
		context.fill(0, 0, 8, h, ColorUtil.argb(edgeAlpha / 2, 220, 30, 30));
		context.fill(w - 8, 0, w, h, ColorUtil.argb(edgeAlpha / 2, 220, 30, 30));
	}
}
