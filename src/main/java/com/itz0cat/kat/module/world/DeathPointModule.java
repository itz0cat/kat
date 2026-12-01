package com.itz0cat.kat.module.world;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.util.ChatUtil;
import com.itz0cat.kat.util.NotificationUtil;

public class DeathPointModule extends Module {
	private final BoolSetting autoRemove = bool("Auto Remove (<5m)", "Remove Death waypoint once you get within 5 blocks", true);

	private boolean wasDead;
	private double deathX, deathY, deathZ;
	private boolean hasActiveDeath;

	public DeathPointModule() {
		super("Death Point", "Automatically creates a waypoint where you died and cleans up on return", Category.WORLD);
	}

	@Override
	protected void onDisable() {
		wasDead = false;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			wasDead = false;
			return;
		}
		boolean dead = mc.player.isDead() || mc.player.getHealth() <= 0.0f;
		if (dead && !wasDead) {
			deathX = mc.player.getX();
			deathY = mc.player.getY();
			deathZ = mc.player.getZ();
			hasActiveDeath = true;

			KatClient kat = KatClient.getInstance();
			if (kat != null) {
				WaypointsModule wp = kat.getModuleManager().get(WaypointsModule.class);
				if (wp != null) {
					wp.addWaypoint("Death", deathX, deathY, deathZ, 0xFFEF4444, wp.getCurrentWorldKey(), wp.getCurrentDimension());
				}
			}
			String coords = String.format("%.0f, %.0f, %.0f", deathX, deathY, deathZ);
			ChatUtil.warn("Death Point saved at " + coords + " (" + getDimShort() + ")");
			NotificationUtil.warn("Death Point", coords);
		}
		wasDead = dead;

		if (!dead && hasActiveDeath && autoRemove.isEnabled()) {
			double dx = mc.player.getX() - deathX;
			double dy = mc.player.getY() - deathY;
			double dz = mc.player.getZ() - deathZ;
			if (dx * dx + dy * dy + dz * dz <= 25.0) {
				hasActiveDeath = false;
				KatClient kat = KatClient.getInstance();
				if (kat != null) {
					WaypointsModule wp = kat.getModuleManager().get(WaypointsModule.class);
					if (wp != null) {
						wp.removeWaypoint("Death");
					}
				}
			}
		}
	}

	private String getDimShort() {
		if (mc.world == null) {
			return "world";
		}
		return mc.world.getRegistryKey().getValue().getPath();
	}
}
