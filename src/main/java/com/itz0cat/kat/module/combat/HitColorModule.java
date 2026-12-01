package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.ColorSetting;

public class HitColorModule extends Module {
	private final ColorSetting overlayColor = color("Hit Color", "Entity hurt tint color", 0x99EF4444);

	public HitColorModule() {
		super("Hit Color", "Customizes the flash tint color when entities take damage", Category.COMBAT_QOL);
	}

	public int getMixColorArgb() {
		return overlayColor.getArgb();
	}
}
