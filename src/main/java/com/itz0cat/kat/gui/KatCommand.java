package com.itz0cat.kat.gui;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.module.chat.ChatMacrosModule;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import com.itz0cat.kat.util.ChatUtil;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;

public final class KatCommand {
	private KatCommand() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommandManager.literal("kat")
				.executes(ctx -> {
					KatClient.getInstance().requestOpenGui(false);
					return 1;
				})
				.then(ClientCommandManager.literal("hud").executes(ctx -> {
					KatClient.getInstance().requestOpenGui(true);
					return 1;
				}))
				.then(ClientCommandManager.literal("toggle")
					.then(ClientCommandManager.argument("module", StringArgumentType.greedyString())
						.executes(ctx -> {
							String name = StringArgumentType.getString(ctx, "module");
							Module module = KatClient.getInstance().getModuleManager().getByName(name);
							if (module == null) {
								ChatUtil.warn("Unknown module: " + name);
								return 0;
							}
							module.toggle();
							ChatUtil.info(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
							return 1;
						})))
				.then(ClientCommandManager.literal("macro")
					.then(ClientCommandManager.argument("slot", IntegerArgumentType.integer(1, 20))
						.executes(ctx -> {
							int slot = IntegerArgumentType.getInteger(ctx, "slot");
							ChatMacrosModule mod = KatClient.getInstance().getModuleManager().get(ChatMacrosModule.class);
							if (mod == null || !mod.isEnabled()) {
								ChatUtil.warn("Chat Macros is disabled.");
								return 0;
							}
							mod.triggerMacro(slot - 1);
							return 1;
						})))
				.then(ClientCommandManager.literal("testpayment")
					.then(ClientCommandManager.argument("amount", DoubleArgumentType.doubleArg(0))
						.then(ClientCommandManager.argument("player", StringArgumentType.word())
							.executes(ctx -> {
								double amount = DoubleArgumentType.getDouble(ctx, "amount");
								String player = StringArgumentType.getString(ctx, "player");
								PaymentToastModule mod = KatClient.getInstance().getModuleManager().get(PaymentToastModule.class);
								if (mod == null) {
									return 0;
								}
								mod.triggerTestToast(amount, player);
								return 1;
							}))))
				.then(ClientCommandManager.literal("profile")
					.then(ClientCommandManager.literal("save")
						.then(ClientCommandManager.argument("name", StringArgumentType.word())
							.executes(ctx -> {
								String name = StringArgumentType.getString(ctx, "name");
								boolean ok = KatClient.getInstance().getConfigManager().saveProfile(name);
								ChatUtil.info(ok ? "Saved profile: " + name : "Could not save profile: " + name);
								return ok ? 1 : 0;
							})))
					.then(ClientCommandManager.literal("load")
						.then(ClientCommandManager.argument("name", StringArgumentType.word())
							.executes(ctx -> {
								String name = StringArgumentType.getString(ctx, "name");
								boolean ok = KatClient.getInstance().getConfigManager().loadProfile(name);
								ChatUtil.info(ok ? "Loaded profile: " + name : "Profile not found: " + name);
								return ok ? 1 : 0;
							})))
					.then(ClientCommandManager.literal("delete")
						.then(ClientCommandManager.argument("name", StringArgumentType.word())
							.executes(ctx -> {
								String name = StringArgumentType.getString(ctx, "name");
								boolean ok = KatClient.getInstance().getConfigManager().deleteProfile(name);
								ChatUtil.info(ok ? "Deleted profile: " + name : "Profile not found: " + name);
								return ok ? 1 : 0;
							}))))
			)
		);
	}
}
