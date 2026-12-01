package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class CpsModule extends HudModule {
	private final BoolSetting showRight = bool("Show Right CPS", "Display right-click CPS next to left-click CPS", true);

	private final Deque<Long> leftClicks = new ArrayDeque<>();
	private final Deque<Long> rightClicks = new ArrayDeque<>();
	private boolean prevAttackDown;
	private boolean prevUseDown;

	public CpsModule() {
		super("CPS", "Displays real attack and use clicks per second (1s window)", 110, 6);
	}

	public void recordLeftClick() {
		long now = System.currentTimeMillis();
		synchronized (leftClicks) {
			leftClicks.addLast(now);
			prune(leftClicks, now);
		}
	}

	public void recordRightClick() {
		long now = System.currentTimeMillis();
		synchronized (rightClicks) {
			rightClicks.addLast(now);
			prune(rightClicks, now);
		}
	}

	public int getLeftCps() {
		long now = System.currentTimeMillis();
		synchronized (leftClicks) {
			prune(leftClicks, now);
			return leftClicks.size();
		}
	}

	public int getRightCps() {
		long now = System.currentTimeMillis();
		synchronized (rightClicks) {
			prune(rightClicks, now);
			return rightClicks.size();
		}
	}

	private static void prune(Deque<Long> deque, long now) {
		while (!deque.isEmpty() && now - deque.peekFirst() > 1000L) {
			deque.removeFirst();
		}
	}

	@Override
	protected void onTick() {
		if (mc == null || mc.options == null) {
			return;
		}
		// Fallback for touch/keyboard-bound attack/use keys
		boolean atk = mc.options.attackKey.isPressed();
		if (atk && !prevAttackDown && mc.currentScreen == null) {
			// MouseMixin records raw mouse clicks; this only fires if bound to non-mouse or touch
			if (leftClicks.isEmpty() || System.currentTimeMillis() - leftClicks.peekLast() > 40L) {
				recordLeftClick();
			}
		}
		prevAttackDown = atk;

		boolean use = mc.options.useKey.isPressed();
		if (use && !prevUseDown && mc.currentScreen == null) {
			if (rightClicks.isEmpty() || System.currentTimeMillis() - rightClicks.peekLast() > 40L) {
				recordRightClick();
			}
		}
		prevUseDown = use;
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		int l = getLeftCps();
		int r = getRightCps();
		String line = showRight.isEnabled() ? ("CPS: " + l + " | " + r) : ("CPS: " + l);
		drawTextBox(context, List.of(line));
	}
}
