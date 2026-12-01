package com.itz0cat.kat;

import com.itz0cat.kat.config.ConfigManager;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.core.ModuleRegistry;
import com.itz0cat.kat.gui.HudEditorScreen;
import com.itz0cat.kat.gui.KatCommand;
import com.itz0cat.kat.gui.KatScreen;
import com.itz0cat.kat.hud.HudManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public class KatClient implements ClientModInitializer {
	public static final String MOD_ID = "kat";
	public static final String MOD_NAME = "Kat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	public static final KeyBinding.Category KEY_CATEGORY = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

	private static KatClient instance;

	private HudManager hudManager;
	private ModuleManager moduleManager;
	private ConfigManager configManager;
	private KeyBinding openGuiKey;

	private int pendingGuiTicks;
	private boolean pendingHudEditor;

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

	public void requestOpenGui(boolean hudEditor) {
		this.pendingHudEditor = hudEditor;
		this.pendingGuiTicks = 1;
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

		this.openGuiKey = KeyBindingHelper.registerKeyBinding(
			new KeyBinding("key.kat.open_gui", InputUtil.GLFW_KEY_RIGHT_SHIFT, KEY_CATEGORY)
		);

		KatCommand.register();

		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof TitleScreen || screen instanceof GameMenuScreen) {
				Screens.getButtons(screen).add(
					ButtonWidget.builder(Text.literal(MOD_NAME), btn -> client.setScreen(new KatScreen(screen)))
						.dimensions(scaledWidth - 66, 6, 60, 20)
						.build()
				);
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (pendingGuiTicks > 0) {
				pendingGuiTicks--;
				if (pendingGuiTicks == 0) {
					client.setScreen(pendingHudEditor ? new HudEditorScreen(null) : new KatScreen(null));
				}
			}
			while (openGuiKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new KatScreen(null));
				}
			}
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
