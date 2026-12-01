package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class PotionEffectsModule extends HudModule {
	private final BoolSetting blinkLow = bool("Blink Under 10s", "Blink effect entry when under 10 seconds left", true);

	public PotionEffectsModule() {
		super("Potion Effects", "Shows active potion effects with icon, amplifier, and timer", 6, 172);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		List<StatusEffectInstance> effects = new ArrayList<>();
		if (isPlayerReady()) {
			Collection<StatusEffectInstance> active = mc.player.getStatusEffects();
			effects.addAll(active);
		}
		if (effects.isEmpty()) {
			if (!preview) {
				return;
			}
			effects.add(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
			effects.add(new StatusEffectInstance(StatusEffects.REGENERATION, 140, 0));
		}

		int rowH = 20;
		int maxW = 60;
		List<String> texts = new ArrayList<>(effects.size());
		for (StatusEffectInstance inst : effects) {
			String name = inst.getEffectType().value().getName().getString();
			String amp = toRoman(inst.getAmplifier() + 1);
			String dur = formatDuration(inst);
			String line = name + (amp.isEmpty() ? "" : " " + amp) + " " + dur;
			texts.add(line);
			maxW = Math.max(maxW, mc.textRenderer.getWidth(line));
		}

		int boxW = 24 + maxW + 6;
		int boxH = effects.size() * rowH + 4;
		this.lastWidth = Math.max(60, boxW);
		this.lastHeight = Math.max(20, boxH);

		boolean blinkOff = blinkLow.isEnabled() && ((System.currentTimeMillis() / 350L) % 2L == 0L);

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		int y = 2;
		for (int i = 0; i < effects.size(); i++) {
			StatusEffectInstance inst = effects.get(i);
			boolean low = !inst.isInfinite() && inst.getDuration() < 200;
			if (!low || !blinkOff) {
				Identifier tex = InGameHud.getEffectTexture(inst.getEffectType());
				context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, tex, 3, y + 1, 18, 18);
				int col = low ? 0xFFF87171 : textColor.getArgb();
				context.drawText(mc.textRenderer, texts.get(i), 24, y + 6, col, shadow.isEnabled());
			}
			y += rowH;
		}
		endScaled(context);
	}

	public static String formatDuration(StatusEffectInstance inst) {
		if (inst.isInfinite()) {
			return "**:**";
		}
		int seconds = Math.max(0, inst.getDuration() / 20);
		int mins = seconds / 60;
		int secs = seconds % 60;
		return String.format(Locale.ROOT, "%d:%02d", mins, secs);
	}

	public static String toRoman(int level) {
		return switch (level) {
			case 1 -> "";
			case 2 -> "II";
			case 3 -> "III";
			case 4 -> "IV";
			case 5 -> "V";
			default -> Integer.toString(level);
		};
	}
}
