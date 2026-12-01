package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.PlayerInput;

public class KeystrokesModule extends HudModule {
	private final BoolSetting showMouse = bool("Show LMB/RMB", "Display left and right click boxes", true);
	private final BoolSetting showSpaceSneak = bool("Show Space/Sneak", "Display jump and sneak keys", true);
	private final BoolSetting showCpsOnMouse = bool("Show CPS", "Display CPS inside LMB/RMB boxes", true);
	private final ColorSetting pressedColor = color("Pressed Color", "Highlight color when key is pressed", 0xCCF3F4F6);

	public KeystrokesModule() {
		super("Keystrokes", "Shows live W/A/S/D/Space/Sneak/LMB/RMB key states", 6, 224);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		boolean w = false, a = false, s = false, d = false, space = false, sneak = false, lmb = false, rmb = false;
		if (mc.options != null) {
			w = mc.options.forwardKey.isPressed();
			a = mc.options.leftKey.isPressed();
			s = mc.options.backKey.isPressed();
			d = mc.options.rightKey.isPressed();
			space = mc.options.jumpKey.isPressed();
			sneak = mc.options.sneakKey.isPressed();
			lmb = mc.options.attackKey.isPressed();
			rmb = mc.options.useKey.isPressed();
		}
		if (mc.player != null && mc.player.input != null) {
			PlayerInput pi = mc.player.input.playerInput;
			w |= pi.forward();
			s |= pi.backward();
			a |= pi.left();
			d |= pi.right();
			space |= pi.jump();
			sneak |= pi.sneak();
		}

		int keySize = 20;
		int gap = 2;
		int totalW = keySize * 3 + gap * 2;
		int y = 0;

		int totalH = keySize * 2 + gap;
		if (showMouse.isEnabled()) {
			totalH += 20 + gap;
		}
		if (showSpaceSneak.isEnabled()) {
			totalH += 16 + gap + 16 + gap;
		}
		this.lastWidth = totalW;
		this.lastHeight = totalH;

		beginScaled(context);
		drawKeyBox(context, keySize + gap, y, keySize, keySize, "W", w);
		y += keySize + gap;
		drawKeyBox(context, 0, y, keySize, keySize, "A", a);
		drawKeyBox(context, keySize + gap, y, keySize, keySize, "S", s);
		drawKeyBox(context, (keySize + gap) * 2, y, keySize, keySize, "D", d);
		y += keySize + gap;

		if (showMouse.isEnabled()) {
			int halfW = (totalW - gap) / 2;
			String lLabel = "LMB";
			String rLabel = "RMB";
			if (showCpsOnMouse.isEnabled() && KatClient.getInstance() != null) {
				CpsModule cps = KatClient.getInstance().getModuleManager().get(CpsModule.class);
				if (cps != null) {
					lLabel = "L " + cps.getLeftCps();
					rLabel = "R " + cps.getRightCps();
				}
			}
			drawKeyBox(context, 0, y, halfW, 20, lLabel, lmb);
			drawKeyBox(context, halfW + gap, y, totalW - halfW - gap, 20, rLabel, rmb);
			y += 20 + gap;
		}

		if (showSpaceSneak.isEnabled()) {
			drawKeyBox(context, 0, y, totalW, 16, "-----", space);
			y += 16 + gap;
			drawKeyBox(context, 0, y, totalW, 16, "SNEAK", sneak);
		}
		endScaled(context);
	}

	private void drawKeyBox(DrawContext ctx, int x, int y, int w, int h, String label, boolean pressed) {
		int bg = pressed
			? pressedColor.getArgb()
			: (background.isEnabled() ? ColorUtil.argb(140, 18, 20, 28) : ColorUtil.argb(70, 18, 20, 28));
		ctx.fill(x, y, x + w, y + h, bg);
		int fg = pressed ? 0xFF111827 : textColor.getArgb();
		int tx = x + (w - mc.textRenderer.getWidth(label)) / 2;
		int ty = y + (h - mc.textRenderer.fontHeight) / 2;
		ctx.drawText(mc.textRenderer, label, tx, ty, fg, !pressed && shadow.isEnabled());
	}
}
