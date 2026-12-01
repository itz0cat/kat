package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;

public class AutoWalkModule extends Module {
	private final BoolSetting cancelOnManualInput = bool("Cancel On Manual Move", "Disable Auto Walk when you press movement keys", true);
	private int warmupTicks;

	public AutoWalkModule() {
		super("Auto Walk", "Walks forward automatically until disabled or cancelled manually", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		warmupTicks = 4;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.options == null) {
			return;
		}
		if (warmupTicks > 0) {
			warmupTicks--;
			return;
		}
		if (cancelOnManualInput.isEnabled() && mc.currentScreen == null) {
			boolean manual = mc.options.backKey.isPressed()
				|| mc.options.leftKey.isPressed()
				|| mc.options.rightKey.isPressed()
				|| mc.options.forwardKey.isPressed();
			if (manual) {
				setEnabled(false, true);
			}
		}
	}
}
