package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;

public class LowFireShieldTweakModule extends Module {
	private final NumberSetting fireOffsetY = number("Fire Offset Y", "Vertical offset for first-person fire overlay", -0.25, -0.5, 0.0, 0.05);
	private final NumberSetting shieldOffsetY = number("Shield Offset Y", "Vertical offset for held shield", -0.15, -0.4, 0.1, 0.05);

	public LowFireShieldTweakModule() {
		super("Low Fire/Shield", "Lowers the first-person fire overlay and shield position", Category.COMBAT_QOL);
	}

	public float getFireOffsetY() {
		return fireOffsetY.asFloat();
	}

	public float getShieldOffsetY() {
		return shieldOffsetY.asFloat();
	}
}
