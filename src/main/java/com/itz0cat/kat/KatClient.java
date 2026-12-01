package com.itz0cat.kat;

import com.itz0cat.kat.config.ConfigManager;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.core.ModuleRegistry;
import com.itz0cat.kat.hud.HudManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class KatClient implements ClientModInitializer {
	public static final String MOD_ID = "kat";
	public static final String MOD_NAME = "Kat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	private static KatClient instance;

	private HudManager hudManager;
	private ModuleManager moduleManager;
	private ConfigManager configManager;

	public static KatClient getInstance() {
		return instance;
	}

	public HudManager getHudManager() {
		return hudManager;
	}

	public ModuleManager getModuleManager() {
		return moduleManager;
	}

	public ConfigManager getConfigManager() {
		return configManager;
	}

	@Override
	public void onInitializeClient() {
		instance = this;

		this.hudManager = new HudManager();
		this.moduleManager = new ModuleManager(hudManager);
		Path configDir = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
		this.configManager = new ConfigManager(configDir, moduleManager, hudManager);
		this.moduleManager.setChangeHook(configManager::markDirty);

		ModuleRegistry.registerAll(moduleManager);
		configManager.load();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			moduleManager.onTick(client);
			configManager.tickAutosave();
		});

		HudElementRegistry.attachElementAfter(
			VanillaHudElements.BOSS_BAR,
			Identifier.of(MOD_ID, "hud"),
			(drawContext, tickCounter) -> {
				hudManager.renderAll(drawContext, tickCounter);
				moduleManager.onHudRender(drawContext, tickCounter);
			}
		);

		WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> moduleManager.onWorldRender(context));

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			ServerInfo server = client.getCurrentServerEntry();
			if (server != null && server.address != null) {
				String profile = configManager.getProfileForServer(server.address);
				if (profile != null && !profile.isBlank()) {
					configManager.loadProfile(profile);
				}
			}
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> configManager.save());

		LOGGER.info("Kat initialized with {} modules.", moduleManager.getModules().size());
	}
}
