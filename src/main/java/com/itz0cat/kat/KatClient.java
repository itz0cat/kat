package com.itz0cat.kat;

import com.itz0cat.kat.config.ConfigManager;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.core.ModuleRegistry;
import com.itz0cat.kat.gui.HudEditorScreen;
import com.itz0cat.kat.gui.KatCommand;
import com.itz0cat.kat.gui.KatScreen;
import com.itz0cat.kat.hud.HudManager;
import com.itz0cat.kat.module.chat.ChatFilterModule;
import com.itz0cat.kat.module.chat.ChatHistoryKeepModule;
import com.itz0cat.kat.module.combat.ComboCounterModule;
import com.itz0cat.kat.module.combat.ReachDisplayModule;
import com.itz0cat.kat.module.combat.TargetHudModule;
import com.itz0cat.kat.module.inventory.InventorySortModule;
import com.itz0cat.kat.module.inventory.QuickStackModule;
import com.itz0cat.kat.module.inventory.ShulkerTooltipComponent;
import com.itz0cat.kat.module.inventory.ShulkerTooltipData;
import com.itz0cat.kat.module.utility.AutoReconnectModule;
import com.itz0cat.kat.module.utility.ConfigProfilesModule;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import com.itz0cat.kat.module.world.BlockHighlightModule;
import com.itz0cat.kat.util.InventoryUtil;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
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
			if (screen instanceof DisconnectedScreen) {
				AutoReconnectModule reconnect = moduleManager.get(AutoReconnectModule.class);
				if (reconnect != null && reconnect.isEnabled()) {
					Screens.getButtons(screen).add(
						ButtonWidget.builder(Text.literal("Cancel AutoReconnect"), btn -> {
							reconnect.cancelCurrentAttempt();
							btn.setMessage(Text.literal("AutoReconnect Cancelled"));
							btn.active = false;
						}).dimensions(scaledWidth / 2 - 80, 6, 160, 20).build()
					);
				}
			}
			if (screen instanceof HandledScreen<?> handled) {
				InventorySortModule sort = moduleManager.get(InventorySortModule.class);
				QuickStackModule quickStack = moduleManager.get(QuickStackModule.class);
				int bx = scaledWidth / 2 + 32;
				int by = Math.max(4, scaledHeight / 2 - 106);
				if (sort != null && sort.isEnabled()) {
					Screens.getButtons(screen).add(
						ButtonWidget.builder(Text.literal("Sort"), btn -> sort.sortScreen(handled))
							.dimensions(bx, by, 44, 20)
							.build()
					);
					bx += 48;
				}
				if (quickStack != null && quickStack.isEnabled() && !(screen instanceof InventoryScreen)) {
					Screens.getButtons(screen).add(
						ButtonWidget.builder(Text.literal("Stack"), btn -> quickStack.quickStack(handled))
							.dimensions(bx, by, 48, 20)
							.build()
					);
				}
			}
		});

		TooltipComponentCallback.EVENT.register(data -> {
			if (data instanceof ShulkerTooltipData shulkerData) {
				return new ShulkerTooltipComponent(shulkerData);
			}
			return null;
		});

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClient()) {
				ComboCounterModule combo = moduleManager.get(ComboCounterModule.class);
				if (combo != null) {
					combo.onPlayerAttack(entity);
				}
				ReachDisplayModule reach = moduleManager.get(ReachDisplayModule.class);
				if (reach != null) {
					reach.onPlayerAttack(entity);
				}
				TargetHudModule targetHud = moduleManager.get(TargetHudModule.class);
				if (targetHud != null) {
					targetHud.onPlayerAttack(entity);
				}
			}
			return ActionResult.PASS;
		});

		registerChatCallbacks();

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
			InventoryUtil.tick(client);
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

		WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outlineRenderState) -> {
			BlockHighlightModule bh = moduleManager.get(BlockHighlightModule.class);
			if (bh != null && bh.isEnabled()) {
				return bh.renderCustomOutline(context, outlineRenderState);
			}
			return true;
		});

		WorldRenderEvents.BEFORE_TRANSLUCENT.register(context -> moduleManager.onWorldRender(context));

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			ChatHistoryKeepModule hist = moduleManager.get(ChatHistoryKeepModule.class);
			if (hist != null) {
				hist.restoreHistory();
			}
			ServerInfo server = client.getCurrentServerEntry();
			AutoReconnectModule reconnect = moduleManager.get(AutoReconnectModule.class);
			if (reconnect != null) {
				reconnect.rememberServer(server);
				reconnect.onSuccessfulJoin();
			}
			ConfigProfilesModule profiles = moduleManager.get(ConfigProfilesModule.class);
			if (profiles != null) {
				profiles.onServerJoin(server);
			}
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			InventoryUtil.clearQueue();
			ChatHistoryKeepModule hist = moduleManager.get(ChatHistoryKeepModule.class);
			if (hist != null) {
				hist.saveCurrentHistory();
			}
		});

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> configManager.save());

		LOGGER.info("Kat initialized with {} modules.", moduleManager.getModules().size());
	}

	private void registerChatCallbacks() {
		ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
			ChatFilterModule filter = moduleManager.get(ChatFilterModule.class);
			if (filter != null && message != null && filter.shouldHide(message.getString())) {
				return false;
			}
			return true;
		});

		ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
			if (overlay) {
				return true;
			}
			ChatFilterModule filter = moduleManager.get(ChatFilterModule.class);
			if (filter != null && message != null && filter.shouldHide(message.getString())) {
				return false;
			}
			return true;
		});

		ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
			PaymentToastModule pay = moduleManager.get(PaymentToastModule.class);
			if (pay != null) {
				pay.onIncomingMessage(message);
			}
		});

		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) {
				PaymentToastModule pay = moduleManager.get(PaymentToastModule.class);
				if (pay != null) {
					pay.onIncomingMessage(message);
				}
			}
		});
	}
}
