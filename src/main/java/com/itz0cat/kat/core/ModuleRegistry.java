package com.itz0cat.kat.core;

import com.itz0cat.kat.module.chat.ChatFilterModule;
import com.itz0cat.kat.module.chat.ChatHistoryKeepModule;
import com.itz0cat.kat.module.chat.ChatMacrosModule;
import com.itz0cat.kat.module.chat.ChatTimestampsModule;
import com.itz0cat.kat.module.chat.CompactChatModule;
import com.itz0cat.kat.module.chat.LongerChatModule;
import com.itz0cat.kat.module.chat.MentionHighlightModule;
import com.itz0cat.kat.module.chat.MessageCopyModule;
import com.itz0cat.kat.module.chat.SmoothChatModule;
import com.itz0cat.kat.module.combat.AttackCooldownRingModule;
import com.itz0cat.kat.module.combat.ComboCounterModule;
import com.itz0cat.kat.module.combat.DamageIndicatorsModule;
import com.itz0cat.kat.module.combat.HitColorModule;
import com.itz0cat.kat.module.combat.HurtDirectionIndicatorModule;
import com.itz0cat.kat.module.combat.LowFireShieldTweakModule;
import com.itz0cat.kat.module.combat.LowHealthAlertModule;
import com.itz0cat.kat.module.combat.ReachDisplayModule;
import com.itz0cat.kat.module.combat.TargetHudModule;
import com.itz0cat.kat.module.hud.ArmorHotswapHudModule;
import com.itz0cat.kat.module.hud.ArmorStatusModule;
import com.itz0cat.kat.module.hud.BiomeModule;
import com.itz0cat.kat.module.hud.ClockModule;
import com.itz0cat.kat.module.hud.CompassModule;
import com.itz0cat.kat.module.hud.CoordinatesModule;
import com.itz0cat.kat.module.hud.CpsModule;
import com.itz0cat.kat.module.hud.DayCounterModule;
import com.itz0cat.kat.module.hud.FastChestLookModule;
import com.itz0cat.kat.module.hud.FpsModule;
import com.itz0cat.kat.module.hud.ItemCounterModule;
import com.itz0cat.kat.module.hud.KeystrokesModule;
import com.itz0cat.kat.module.hud.MemoryCpuModule;
import com.itz0cat.kat.module.hud.PingModule;
import com.itz0cat.kat.module.hud.PotionEffectsModule;
import com.itz0cat.kat.module.hud.ServerInfoModule;
import com.itz0cat.kat.module.hud.SpeedModule;
import com.itz0cat.kat.module.inventory.ArmorSwapModule;
import com.itz0cat.kat.module.inventory.AutoRefillModule;
import com.itz0cat.kat.module.inventory.DurabilityWarningModule;
import com.itz0cat.kat.module.inventory.HotbarItemNamesModule;
import com.itz0cat.kat.module.inventory.HotbarSwapModule;
import com.itz0cat.kat.module.inventory.InventorySortModule;
import com.itz0cat.kat.module.inventory.QuickStackModule;
import com.itz0cat.kat.module.inventory.ShulkerPreviewModule;
import com.itz0cat.kat.module.inventory.ToolSwapModule;
import com.itz0cat.kat.module.inventory.TotemRefillModule;
import com.itz0cat.kat.module.movement.AutoWalkModule;
import com.itz0cat.kat.module.movement.FreelookModule;
import com.itz0cat.kat.module.movement.FullbrightModule;
import com.itz0cat.kat.module.movement.NoHurtCamModule;
import com.itz0cat.kat.module.movement.NoViewBobModule;
import com.itz0cat.kat.module.movement.PerspectiveLockModule;
import com.itz0cat.kat.module.movement.ToggleSneakModule;
import com.itz0cat.kat.module.movement.ToggleSprintModule;
import com.itz0cat.kat.module.movement.ZoomModule;
import com.itz0cat.kat.module.utility.AutoReconnectModule;
import com.itz0cat.kat.module.utility.ConfigProfilesModule;
import com.itz0cat.kat.module.utility.ModuleSearchFavoritesModule;
import com.itz0cat.kat.module.utility.NightVisionMessagesModule;
import com.itz0cat.kat.module.utility.NotificationsModule;
import com.itz0cat.kat.module.utility.PaymentToastModule;
import com.itz0cat.kat.module.utility.ScreenshotHelperModule;
import com.itz0cat.kat.module.utility.ServerListPingPlusModule;
import com.itz0cat.kat.module.world.BlockHighlightModule;
import com.itz0cat.kat.module.world.ChunkBordersModule;
import com.itz0cat.kat.module.world.ClearWeatherTimeLockModule;
import com.itz0cat.kat.module.world.DeathPointModule;
import com.itz0cat.kat.module.world.EntityCullerModule;
import com.itz0cat.kat.module.world.LightLevelOverlayModule;
import com.itz0cat.kat.module.world.ParticleLimiterModule;
import com.itz0cat.kat.module.world.WaypointsModule;

public final class ModuleRegistry {
	private ModuleRegistry() {
	}

	public static void registerAll(ModuleManager manager) {
		// HUD (1-15 + bonus)
		manager.register(new CoordinatesModule());
		manager.register(new FpsModule());
		manager.register(new PingModule());
		manager.register(new ArmorStatusModule());
		manager.register(new PotionEffectsModule());
		manager.register(new KeystrokesModule());
		manager.register(new CpsModule());
		manager.register(new CompassModule());
		manager.register(new ClockModule());
		manager.register(new BiomeModule());
		manager.register(new SpeedModule());
		manager.register(new ItemCounterModule());
		manager.register(new MemoryCpuModule());
		manager.register(new DayCounterModule());
		manager.register(new ServerInfoModule());
		manager.register(new ArmorHotswapHudModule());
		manager.register(new FastChestLookModule());

		// Movement (16-24)
		manager.register(new ToggleSprintModule());
		manager.register(new ToggleSneakModule());
		manager.register(new AutoWalkModule());
		manager.register(new ZoomModule());
		manager.register(new FreelookModule());
		manager.register(new PerspectiveLockModule());
		manager.register(new FullbrightModule());
		manager.register(new NoHurtCamModule());
		manager.register(new NoViewBobModule());

		// Inventory (25-34)
		manager.register(new AutoRefillModule());
		manager.register(new InventorySortModule());
		manager.register(new QuickStackModule());
		manager.register(new HotbarSwapModule());
		manager.register(new ToolSwapModule());
		manager.register(new ArmorSwapModule());
		manager.register(new TotemRefillModule());
		manager.register(new ShulkerPreviewModule());
		manager.register(new DurabilityWarningModule());
		manager.register(new HotbarItemNamesModule());

		// Combat QoL (35-42 + bonus)
		manager.register(new HitColorModule());
		manager.register(new DamageIndicatorsModule());
		manager.register(new ComboCounterModule());
		manager.register(new ReachDisplayModule());
		manager.register(new LowHealthAlertModule());
		manager.register(new TargetHudModule());
		manager.register(new LowFireShieldTweakModule());
		manager.register(new AttackCooldownRingModule());
		manager.register(new HurtDirectionIndicatorModule());

		// Chat (43-50 + Smooth Chat)
		manager.register(new ChatTimestampsModule());
		manager.register(new ChatFilterModule());
		manager.register(new MentionHighlightModule());
		manager.register(new MessageCopyModule());
		manager.register(new ChatHistoryKeepModule());
		manager.register(new ChatMacrosModule());
		manager.register(new LongerChatModule());
		manager.register(new CompactChatModule());
		manager.register(new SmoothChatModule());

		// World (51-58)
		manager.register(new WaypointsModule());
		manager.register(new DeathPointModule());
		manager.register(new BlockHighlightModule());
		manager.register(new ChunkBordersModule());
		manager.register(new LightLevelOverlayModule());
		manager.register(new EntityCullerModule());
		manager.register(new ParticleLimiterModule());
		manager.register(new ClearWeatherTimeLockModule());

		// Utility (59-64 + Payment Toast + Night Vision Messages)
		manager.register(new ScreenshotHelperModule());
		manager.register(new AutoReconnectModule());
		manager.register(new ServerListPingPlusModule());
		manager.register(new ConfigProfilesModule());
		manager.register(new ModuleSearchFavoritesModule());
		manager.register(new NotificationsModule());
		manager.register(new PaymentToastModule());
		manager.register(new NightVisionMessagesModule());
	}
}
