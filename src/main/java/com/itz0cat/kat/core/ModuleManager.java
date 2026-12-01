package com.itz0cat.kat.core;

import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.setting.KeybindSetting;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ModuleManager {
	private final Map<String, Module> byName = new LinkedHashMap<>();
	private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();
	private final Map<Integer, Boolean> previousKeyStates = new HashMap<>();

	private final HudManager hudManager;
	private Runnable changeHook;

	public ModuleManager(HudManager hudManager) {
		this.hudManager = hudManager;
	}

	public void setChangeHook(Runnable changeHook) {
		this.changeHook = changeHook;
		for (Module module : byName.values()) {
			module.setChangeHook(changeHook);
		}
	}

	public void register(Module module) {
		if (module == null) {
			return;
		}
		module.setChangeHook(changeHook);
		byName.put(module.getName().toLowerCase(Locale.ROOT), module);
		byClass.put(module.getClass(), module);
		if (module instanceof HudElement hudElement && hudManager != null) {
			hudManager.register(hudElement);
		}
	}

	public List<Module> getModules() {
		return Collections.unmodifiableList(new ArrayList<>(byName.values()));
	}

	public <T extends Module> T get(Class<T> type) {
		return type.cast(byClass.get(type));
	}

	public Module getByName(String name) {
		if (name == null) {
			return null;
		}
		return byName.get(name.toLowerCase(Locale.ROOT));
	}

	public List<Module> getByCategory(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : byName.values()) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> getFavorites() {
		List<Module> result = new ArrayList<>();
		for (Module module : byName.values()) {
			if (module.isFavorite()) {
				result.add(module);
			}
		}
		return result;
	}

	public List<Module> search(String query, Category categoryFilter, boolean favoritesOnly) {
		String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
		List<Module> result = new ArrayList<>();
		for (Module module : byName.values()) {
			if (favoritesOnly && !module.isFavorite()) {
				continue;
			}
			if (categoryFilter != null && module.getCategory() != categoryFilter) {
				continue;
			}
			if (!q.isEmpty()) {
				boolean nameMatch = module.getName().toLowerCase(Locale.ROOT).contains(q);
				boolean descMatch = module.getDescription().toLowerCase(Locale.ROOT).contains(q);
				if (!nameMatch && !descMatch) {
					continue;
				}
			}
			result.add(module);
		}
		return result;
	}

	public void onTick(MinecraftClient client) {
		if (client == null) {
			return;
		}
		boolean inGame = client.player != null && client.world != null;
		if (inGame && client.currentScreen == null && client.getWindow() != null) {
			pollModuleKeybinds(client);
		}
		for (Module module : byName.values()) {
			if (!module.isEnabled()) {
				continue;
			}
			if (inGame || module.shouldTickInMenus()) {
				module.safeTick();
			}
		}
	}

	private void pollModuleKeybinds(MinecraftClient client) {
		for (Module module : byName.values()) {
			KeybindSetting kb = module.getKeybind();
			if (!kb.isBound()) {
				continue;
			}
			int code = kb.get();
			boolean down = InputUtil.isKeyPressed(client.getWindow(), code);
			boolean prev = previousKeyStates.getOrDefault(code, false);
			if (down && !prev) {
				module.toggle();
			}
		}
		for (Module module : byName.values()) {
			KeybindSetting kb = module.getKeybind();
			if (kb.isBound()) {
				int code = kb.get();
				previousKeyStates.put(code, InputUtil.isKeyPressed(client.getWindow(), code));
			}
		}
	}

	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.options == null || client.options.hudHidden) {
			return;
		}
		if (client.player == null || client.world == null) {
			return;
		}
		for (Module module : byName.values()) {
			if (module.isEnabled() && !(module instanceof HudElement)) {
				module.safeHudRender(context, tickCounter);
			}
		}
	}

	public void onWorldRender(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.player == null || client.world == null) {
			return;
		}
		for (Module module : byName.values()) {
			if (module.isEnabled()) {
				module.safeWorldRender(context);
			}
		}
	}
}
