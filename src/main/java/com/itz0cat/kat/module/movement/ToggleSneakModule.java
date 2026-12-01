package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;

public class ToggleSneakModule extends Module {
	private final BoolSetting alwaysSneak = bool("Always Sneak (Touch)", "Hold sneak whenever this module is enabled (useful on touch)", false);

	private boolean sneakToggled;
	private boolean prevKeyPressed;

	public ToggleSneakModule() {
		super("Toggle Sneak", "Makes the sneak key toggle crouch instead of requiring hold", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		sneakToggled = alwaysSneak.isEnabled();
		prevKeyPressed = mc != null && mc.options != null && mc.options.sneakKey.isPressed();
	}

	@Override
	protected void onDisable() {
		sneakToggled = false;
		prevKeyPressed = false;
	}

	@Override
	protected void onTick() {
		if (mc == null || mc.options == null) {
			return;
		}
		if (alwaysSneak.isEnabled()) {
			sneakToggled = true;
			return;
		}
		boolean pressed = mc.options.sneakKey.isPressed();
		if (pressed && !prevKeyPressed && mc.currentScreen == null) {
			sneakToggled = !sneakToggled;
		}
		prevKeyPressed = pressed;
	}

	public boolean isSneakActive() {
		return isEnabled() && (sneakToggled || alwaysSneak.isEnabled());
	}
}
