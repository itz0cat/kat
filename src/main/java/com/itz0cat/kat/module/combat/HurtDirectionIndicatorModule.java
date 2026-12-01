package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class HurtDirectionIndicatorModule extends Module {
	private final ColorSetting indicatorColor = color("Indicator Color", "Color of the hurt direction marker", 0xEEEF4444);

	private int prevHurtTime;
	private long lastHurtMs;
	private float relativeAngleDeg;

	public HurtDirectionIndicatorModule() {
		super("Hurt Direction", "Shows a directional marker around the crosshair toward incoming damage", Category.COMBAT_QOL);
	}

	@Override
	protected void onDisable() {
		prevHurtTime = 0;
		lastHurtMs = 0L;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			return;
		}
		int ht = mc.player.hurtTime;
		if (ht > prevHurtTime) {
			lastHurtMs = System.currentTimeMillis();
			LivingEntity attacker = mc.player.getAttacker();
			if (attacker != null) {
				relativeAngleDeg = computeRelativeAngle(attacker);
			} else {
				Entity closest = findNearestHostile();
				relativeAngleDeg = closest != null ? computeRelativeAngle(closest) : 180.0f;
			}
		}
		prevHurtTime = ht;
	}

	private float computeRelativeAngle(Entity source) {
		double dx = source.getX() - mc.player.getX();
		double dz = source.getZ() - mc.player.getZ();
		float worldYawToTarget = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		return MathUtil.wrapDegrees(worldYawToTarget - mc.player.getYaw());
	}

	private Entity findNearestHostile() {
		Entity best = null;
		double bestDist = 144.0;
		for (Entity e : mc.world.getEntities()) {
			if (e instanceof LivingEntity && e != mc.player) {
				double d = e.squaredDistanceTo(mc.player);
				if (d < bestDist) {
					bestDist = d;
					best = e;
				}
			}
		}
		return best;
	}

	@Override
	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
		long elapsed = System.currentTimeMillis() - lastHurtMs;
		if (lastHurtMs <= 0L || elapsed > 1200L) {
			return;
		}
		int alpha = Math.round(220 * (1.0f - elapsed / 1200.0f));
		int col = ColorUtil.withAlpha(indicatorColor.getArgb(), alpha);
		int cx = context.getScaledWindowWidth() / 2;
		int cy = context.getScaledWindowHeight() / 2;
		double rad = Math.toRadians(relativeAngleDeg - 90.0);
		int dist = 28;
		int px = cx + (int) Math.round(Math.cos(rad) * dist);
		int py = cy + (int) Math.round(Math.sin(rad) * dist);
		context.fill(px - 3, py - 3, px + 3, py + 3, col);
	}
}
