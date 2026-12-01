package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;

public class FullbrightModule extends Module {
	private final NumberSetting gamma = number("Brightness", "Effective gamma level while enabled", 15.0, 2.0, 20.0, 1.0);

	public FullbrightModule() {
		super("Fullbright", "Raises effective brightness without modifying your saved gamma option", Category.MOVEMENT);
	}

	public double getTargetGamma() {
		return gamma.get();
	}
}
