package com.itz0cat.kat.core;

import com.itz0cat.kat.module.utility.NotificationsModule;

public final class ModuleRegistry {
	private ModuleRegistry() {
	}

	public static void registerAll(ModuleManager manager) {
		// Utility (core notifications registered early)
		manager.register(new NotificationsModule());
	}
}
