package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.EnumSetting;

public class AttackCooldownRingModule extends Module {
	public enum Style {
		BAR,
		RING
	}

	private final EnumSetting<Style> style = enumSetting("Style", "Indicator style near crosshair", Style.RING);
	private final ColorSetting fillColor = color("Color", "Indicator color", 0xFF8A5CF6);
	private final BoolSetting hideWhenFull = bool("Hide When Ready", "Hide indicator when attack cooldown is 100%", true);

	public AttackCooldownRingModule() {
		super("Attack Cooldown", "Shows a configurable attack-strength indicator near the crosshair", Category.COMBAT_QOL);
	}

	@Override
	public void onHudRender(net.minecraft.client.gui.DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
		if (!isPlayerReady()) {
			return;
		}
		float progress = mc.player.getAttackCooldownProgress(0.0f);
		if (hideWhenFull.isEnabled() && progress >= 0.999f) {
			return;
		}
		int cx = context.getScaledWindowWidth() / 2;
		int cy = context.getScaledWindowHeight() / 2;
		int col = fillColor.getArgb();

		if (style.get() == Style.BAR) {
			int w = 24;
			int x = cx - w / 2;
			int y = cy + 12;
			context.fill(x, y, x + w, y + 3, 0x80111827);
			context.fill(x, y, x + Math.round(w * progress), y + 3, col);
		} else {
			// Compact segmented pixel ring around crosshair
			int radius = 10;
			int segments = 16;
			int lit = Math.round(segments * progress);
			for (int i = 0; i < segments; i++) {
				double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i) / segments;
				int px = cx + (int) Math.round(Math.cos(angle) * radius);
				int py = cy + (int) Math.round(Math.sin(angle) * radius);
				int c = i < lit ? col : 0x44111827;
				context.fill(px - 1, py - 1, px + 1, py + 1, c);
			}
		}
	}
}
