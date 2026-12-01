package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DamageIndicatorsModule extends Module {
	private final NumberSetting durationSeconds = number("Duration (s)", "How long floating damage stays visible", 1.2, 0.5, 3.0, 0.1);
	private final NumberSetting textScale = number("Text Scale", "Scale of floating damage numbers", 0.03, 0.01, 0.08, 0.01);

	private static final class Popup {
		final double x, y, z;
		final float amount;
		final long createdAtMs;

		Popup(double x, double y, double z, float amount, long createdAtMs) {
			this.x = x;
			this.y = y;
			this.z = z;
			this.amount = amount;
			this.createdAtMs = createdAtMs;
		}
	}

	private final Map<Integer, Float> trackedHealth = new HashMap<>();
	private final List<Popup> popups = new ArrayList<>();

	public DamageIndicatorsModule() {
		super("Damage Indicators", "Shows floating damage numbers above damaged entities", Category.COMBAT_QOL);
	}

	@Override
	protected void onDisable() {
		trackedHealth.clear();
		popups.clear();
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			trackedHealth.clear();
			return;
		}
		long now = System.currentTimeMillis();
		long maxAge = (long) (durationSeconds.get() * 1000.0);
		popups.removeIf(p -> now - p.createdAtMs > maxAge);

		Map<Integer, Float> nextMap = new HashMap<>();
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity living) || e == mc.player) {
				continue;
			}
			if (e.squaredDistanceTo(mc.player) > 64.0 * 64.0) {
				continue;
			}
			float hp = living.getHealth();
			Float prev = trackedHealth.get(e.getId());
			if (prev != null && hp < prev - 0.05f) {
				float dmg = prev - hp;
				double jitterX = (Math.random() - 0.5) * 0.4;
				double jitterZ = (Math.random() - 0.5) * 0.4;
				popups.add(new Popup(
					e.getX() + jitterX,
					e.getY() + e.getHeight() + 0.35,
					e.getZ() + jitterZ,
					dmg,
					now
				));
			}
			nextMap.put(e.getId(), hp);
		}
		trackedHealth.clear();
		trackedHealth.putAll(nextMap);
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		if (!isPlayerReady() || popups.isEmpty() || mc.textRenderer == null) {
			return;
		}
		var cam = context.worldState().cameraRenderState;
		if (cam == null || !cam.initialized || cam.pos == null) {
			return;
		}
		Vec3d camPos = cam.pos;
		MatrixStack matrices = context.matrices();
		VertexConsumerProvider consumers = context.consumers();
		if (matrices == null || consumers == null) {
			return;
		}
		long now = System.currentTimeMillis();
		long maxAge = (long) (durationSeconds.get() * 1000.0);
		float s = textScale.asFloat();

		for (Iterator<Popup> it = popups.iterator(); it.hasNext(); ) {
			Popup p = it.next();
			float progress = Math.min(1.0f, (float) (now - p.createdAtMs) / Math.max(1L, maxAge));
			int alpha = Math.max(10, Math.round(255 * (1.0f - progress)));
			double rise = progress * 0.7;

			matrices.push();
			matrices.translate(p.x - camPos.x, (p.y + rise) - camPos.y, p.z - camPos.z);
			matrices.multiply(cam.orientation);
			matrices.scale(s, -s, s);

			String text = String.format(Locale.ROOT, "-%.1f", p.amount);
			float x = -mc.textRenderer.getWidth(text) / 2.0f;
			int col = p.amount >= 6.0f
				? ColorUtil.argb(alpha, 239, 68, 68)
				: ColorUtil.argb(alpha, 250, 204, 21);

			mc.textRenderer.draw(
				text,
				x,
				0f,
				col,
				false,
				matrices.peek().getPositionMatrix(),
				consumers,
				TextRenderer.TextLayerType.SEE_THROUGH,
				0,
				LightmapTextureManager.MAX_LIGHT_COORDINATE
			);
			matrices.pop();
		}
	}
}
