package com.itz0cat.kat.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.Setting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class ConfigManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final long AUTOSAVE_DEBOUNCE_MS = 1500L;

	private final Path configDir;
	private final Path mainConfigFile;
	private final Path profilesDir;
	private final ModuleManager moduleManager;
	private final HudManager hudManager;

	private int accentColor = 0xFF8A5CF6;
	private int guiKeyCode = 344; // GLFW_KEY_RIGHT_SHIFT
	private final Map<String, String> serverProfiles = new LinkedHashMap<>();

	private boolean dirty;
	private long lastDirtyAtMs;
	private boolean loading;

	public ConfigManager(Path configDir, ModuleManager moduleManager, HudManager hudManager) {
		this.configDir = configDir;
		this.mainConfigFile = configDir.resolve("kat.json");
		this.profilesDir = configDir.resolve("profiles");
		this.moduleManager = moduleManager;
		this.hudManager = hudManager;
	}

	public int getAccentColor() {
		return accentColor;
	}

	public void setAccentColor(int accentColor) {
		this.accentColor = accentColor;
		markDirty();
	}

	public int getGuiKeyCode() {
		return guiKeyCode;
	}

	public void setGuiKeyCode(int guiKeyCode) {
		this.guiKeyCode = guiKeyCode < KeybindSetting.NONE ? KeybindSetting.NONE : guiKeyCode;
		markDirty();
	}

	public Map<String, String> getServerProfiles() {
		return Collections.unmodifiableMap(serverProfiles);
	}

	public void setServerProfile(String serverAddress, String profileName) {
		if (serverAddress == null || serverAddress.isBlank()) {
			return;
		}
		if (profileName == null || profileName.isBlank()) {
			serverProfiles.remove(serverAddress);
		} else {
			serverProfiles.put(serverAddress, sanitizeProfileName(profileName));
		}
		markDirty();
	}

	public String getProfileForServer(String serverAddress) {
		if (serverAddress == null) {
			return null;
		}
		return serverProfiles.get(serverAddress);
	}

	public void markDirty() {
		if (loading) {
			return;
		}
		this.dirty = true;
		this.lastDirtyAtMs = System.currentTimeMillis();
	}

	public boolean isDirty() {
		return dirty;
	}

	public void tickAutosave() {
		if (dirty && System.currentTimeMillis() - lastDirtyAtMs >= AUTOSAVE_DEBOUNCE_MS) {
			save();
		}
	}

	public synchronized void load() {
		loadFromFile(mainConfigFile, true);
	}

	public synchronized void save() {
		saveToFile(mainConfigFile, true);
		this.dirty = false;
	}

	public synchronized boolean saveProfile(String name) {
		String clean = sanitizeProfileName(name);
		if (clean.isEmpty()) {
			return false;
		}
		return saveToFile(profilesDir.resolve(clean + ".json"), false);
	}

	public synchronized boolean loadProfile(String name) {
		String clean = sanitizeProfileName(name);
		if (clean.isEmpty()) {
			return false;
		}
		Path file = profilesDir.resolve(clean + ".json");
		if (!Files.exists(file)) {
			return false;
		}
		boolean ok = loadFromFile(file, false);
		if (ok) {
			markDirty();
		}
		return ok;
	}

	public synchronized boolean deleteProfile(String name) {
		String clean = sanitizeProfileName(name);
		if (clean.isEmpty()) {
			return false;
		}
		try {
			boolean deleted = Files.deleteIfExists(profilesDir.resolve(clean + ".json"));
			serverProfiles.entrySet().removeIf(e -> clean.equals(e.getValue()));
			if (deleted) {
				markDirty();
			}
			return deleted;
		} catch (IOException e) {
			KatClient.LOGGER.warn("Failed to delete profile '{}': {}", clean, e.getMessage());
			return false;
		}
	}

	public synchronized List<String> listProfiles() {
		if (!Files.isDirectory(profilesDir)) {
			return List.of();
		}
		List<String> names = new ArrayList<>();
		try (Stream<Path> stream = Files.list(profilesDir)) {
			stream.filter(Files::isRegularFile)
				.map(p -> p.getFileName().toString())
				.filter(s -> s.endsWith(".json"))
				.map(s -> s.substring(0, s.length() - 5))
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.forEach(names::add);
		} catch (IOException e) {
			KatClient.LOGGER.warn("Failed to list profiles: {}", e.getMessage());
		}
		return names;
	}

	public static String sanitizeProfileName(String raw) {
		if (raw == null) {
			return "";
		}
		return raw.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
	}

	private boolean loadFromFile(Path file, boolean includeGlobals) {
		if (!Files.exists(file)) {
			return false;
		}
		loading = true;
		try {
			String raw = Files.readString(file, StandardCharsets.UTF_8);
			if (raw.isBlank()) {
				return false;
			}
			JsonElement parsed = JsonParser.parseString(raw);
			if (parsed == null || !parsed.isJsonObject()) {
				return false;
			}
			JsonObject root = parsed.getAsJsonObject();

			if (includeGlobals) {
				if (root.has("accentColor") && root.get("accentColor").isJsonPrimitive()) {
					try {
						accentColor = root.get("accentColor").getAsInt();
					} catch (Exception ignored) {
					}
				}
				if (root.has("guiKeyCode") && root.get("guiKeyCode").isJsonPrimitive()) {
					try {
						guiKeyCode = root.get("guiKeyCode").getAsInt();
					} catch (Exception ignored) {
					}
				}
				if (hudManager != null) {
					if (root.has("hudSnapToGrid") && root.get("hudSnapToGrid").isJsonPrimitive()) {
						hudManager.setSnapToGrid(root.get("hudSnapToGrid").getAsBoolean());
					}
					if (root.has("hudGridSize") && root.get("hudGridSize").isJsonPrimitive()) {
						hudManager.setGridSize(root.get("hudGridSize").getAsInt());
					}
				}
				if (root.has("serverProfiles") && root.get("serverProfiles").isJsonObject()) {
					serverProfiles.clear();
					JsonObject sp = root.getAsJsonObject("serverProfiles");
					for (Map.Entry<String, JsonElement> entry : sp.entrySet()) {
						if (entry.getValue() != null && entry.getValue().isJsonPrimitive()) {
							serverProfiles.put(entry.getKey(), entry.getValue().getAsString());
						}
					}
				}
			}

			if (root.has("modules") && root.get("modules").isJsonObject()) {
				JsonObject modulesObj = root.getAsJsonObject("modules");
				for (Module module : moduleManager.getModules()) {
					JsonElement modElem = modulesObj.get(module.getName());
					if (modElem == null || !modElem.isJsonObject()) {
						continue;
					}
					JsonObject modObj = modElem.getAsJsonObject();
					if (modObj.has("favorite") && modObj.get("favorite").isJsonPrimitive()) {
						module.setFavorite(modObj.get("favorite").getAsBoolean());
					}
					if (modObj.has("settings") && modObj.get("settings").isJsonObject()) {
						JsonObject settingsObj = modObj.getAsJsonObject("settings");
						for (Setting<?> setting : module.getSettings()) {
							if (settingsObj.has(setting.getName())) {
								try {
									setting.fromJson(settingsObj.get(setting.getName()));
								} catch (Exception ignored) {
								}
							}
						}
					}
					if (modObj.has("enabled") && modObj.get("enabled").isJsonPrimitive()) {
						module.setEnabled(modObj.get("enabled").getAsBoolean(), false);
					}
				}
			}

			if (hudManager != null && root.has("hud") && root.get("hud").isJsonObject()) {
				JsonObject hudObj = root.getAsJsonObject("hud");
				for (HudElement element : hudManager.getElements()) {
					JsonElement el = hudObj.get(element.getHudId());
					if (el == null || !el.isJsonObject()) {
						continue;
					}
					JsonObject obj = el.getAsJsonObject();
					if (obj.has("x") && obj.get("x").isJsonPrimitive()) {
						element.setHudX(obj.get("x").getAsInt());
					}
					if (obj.has("y") && obj.get("y").isJsonPrimitive()) {
						element.setHudY(obj.get("y").getAsInt());
					}
					if (obj.has("scale") && obj.get("scale").isJsonPrimitive()) {
						element.setHudScale(obj.get("scale").getAsFloat());
					}
				}
			}
			return true;
		} catch (Exception e) {
			KatClient.LOGGER.warn("Failed to parse config '{}', falling back to defaults: {}", file, e.getMessage());
			return false;
		} finally {
			loading = false;
		}
	}

	private boolean saveToFile(Path file, boolean includeGlobals) {
		try {
			Files.createDirectories(file.getParent());
			JsonObject root = new JsonObject();

			if (includeGlobals) {
				root.addProperty("accentColor", accentColor);
				root.addProperty("guiKeyCode", guiKeyCode);
				if (hudManager != null) {
					root.addProperty("hudSnapToGrid", hudManager.isSnapToGrid());
					root.addProperty("hudGridSize", hudManager.getGridSize());
				}
				JsonObject sp = new JsonObject();
				for (Map.Entry<String, String> entry : serverProfiles.entrySet()) {
					sp.addProperty(entry.getKey(), entry.getValue());
				}
				root.add("serverProfiles", sp);
			}

			JsonObject modulesObj = new JsonObject();
			for (Module module : moduleManager.getModules()) {
				JsonObject modObj = new JsonObject();
				modObj.addProperty("enabled", module.isEnabled());
				modObj.addProperty("favorite", module.isFavorite());
				JsonObject settingsObj = new JsonObject();
				for (Setting<?> setting : module.getSettings()) {
					settingsObj.add(setting.getName(), setting.toJson());
				}
				modObj.add("settings", settingsObj);
				modulesObj.add(module.getName(), modObj);
			}
			root.add("modules", modulesObj);

			if (hudManager != null) {
				JsonObject hudObj = new JsonObject();
				for (HudElement element : hudManager.getElements()) {
					JsonObject el = new JsonObject();
					el.addProperty("x", element.getHudX());
					el.addProperty("y", element.getHudY());
					el.addProperty("scale", element.getHudScale());
					hudObj.add(element.getHudId(), el);
				}
				root.add("hud", hudObj);
			}

			Path tmp = file.resolveSibling(file.getFileName().toString() + ".tmp");
			Files.writeString(tmp, GSON.toJson(root), StandardCharsets.UTF_8);
			Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (Exception e) {
			KatClient.LOGGER.error("Failed to save config '{}': {}", file, e.getMessage());
			return false;
		}
	}
}
