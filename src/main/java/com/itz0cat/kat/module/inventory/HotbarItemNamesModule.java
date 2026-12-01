package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;

public class HotbarItemNamesModule extends Module {
	private final NumberSetting extraTicks = number("Extra Ticks", "Minimum tooltip hold ticks when switching items", 100, 40, 240, 10);

	public HotbarItemNamesModule() {
		super("Hotbar Item Names", "Keeps the selected hotbar item name visible for longer", Category.INVENTORY);
	}

	public int getExtraTicks() {
		return extraTicks.asInt();
	}
}
