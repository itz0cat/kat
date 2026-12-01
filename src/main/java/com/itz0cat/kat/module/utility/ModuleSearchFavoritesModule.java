package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;

public class ModuleSearchFavoritesModule extends Module {
	private final BoolSetting showDescriptions = bool("Show Descriptions", "Show module descriptions in the Kat menu", true);
	private final BoolSetting openFavoritesFirst = bool("Open Favorites First", "Open Kat menu on the Favorites tab when available", false);

	public ModuleSearchFavoritesModule() {
		super("Search & Favorites", "Configures module search and Favorites pinning in the Kat GUI", Category.UTILITY);
		setEnabled(true, false);
	}

	public boolean shouldShowDescriptions() {
		return !isEnabled() || showDescriptions.isEnabled();
	}

	public boolean shouldOpenFavoritesFirst() {
		return isEnabled() && openFavoritesFirst.isEnabled();
	}
}
