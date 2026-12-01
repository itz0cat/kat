package com.itz0cat.kat.module.combat;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.hud.HudElement;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

import java.util.Locale;

public class TargetHudModule extends Module implements HudElement {
	private final NumberSetting scale = number("Scale", "HUD scale", 1.0, 0.5, 2.5, 0.1);
	private final ColorSetting accent = color("Bar Color", "Health bar accent color", 0xFFEF4444);
	private final BoolSetting background = bool("Background", "Draw translucent background", true);
	private final BoolSetting shadow = bool("Shadow", "Draw text shadow", true);

	private LivingEntity currentTarget;
	private long lastTargetMs;
	private int hudX = 220;
	private int hudY = 220;
	private int lastW = 132;
	private int lastH = 38;

	public TargetHudModule() {
		super("Target HUD", "Displays name, health bar, and armor of the entity you look at or hit", Category.COMBAT_QOL);
	}

	public void onPlayerAttack(Entity target) {
		if (isEnabled() && target instanceof LivingEntity living) {
			currentTarget = living;
			lastTargetMs = System.currentTimeMillis();
		}
	}

	@Override
	protected void onDisable() {
		currentTarget = null;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			currentTarget = null;
			return;
		}
		if (mc.targetedEntity instanceof LivingEntity living && living.isAlive()) {
			currentTarget = living;
			lastTargetMs = System.currentTimeMillis();
		} else if (currentTarget != null) {
			if (!currentTarget.isAlive() || currentTarget.isRemoved() || System.currentTimeMillis() - lastTargetMs > 5000L) {
				currentTarget = null;
			}
		}
	}

	@Override
	public String getHudId() {
		return "target_hud";
	}

	@Override
	public String getHudTitle() {
		return "Target HUD";
	}

	@Override
	public int getHudX() {
		return hudX;
	}

	@Override
	public void setHudX(int x) {
		this.hudX = Math.max(0, x);
		notifyChange();
	}

	@Override
	public int getHudY() {
		return hudY;
	}

	@Override
	public void setHudY(int y) {
		this.hudY = Math.max(0, y);
		notifyChange();
	}

	@Override
	public int getDefaultX() {
		return 220;
	}

	@Override
	public int getDefaultY() {
		return 220;
	}

	@Override
	public int getHudWidth() {
		return lastW;
	}

	@Override
	public int getHudHeight() {
		return lastH;
	}

	@Override
	public float getHudScale() {
		return scale.asFloat();
	}

	@Override
	public void setHudScale(float s) {
		scale.set((double) MathUtil.clamp(s, 0.5f, 2.5f));
	}

	@Override
	public boolean isHudActive() {
		return isEnabled();
	}

	@Override
	public void renderHud(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		String name;
		float hp;
		float maxHp;
		int armor;
		if (isPlayerReady() && currentTarget != null && currentTarget.isAlive()) {
			name = currentTarget.getName().getString();
			hp = Math.max(0f, currentTarget.getHealth());
			maxHp = Math.max(1f, currentTarget.getMaxHealth());
			armor = currentTarget.getArmor();
		} else if (preview) {
			name = "Target";
			hp = 16.0f;
			maxHp = 20.0f;
			armor = 12;
		} else {
			return;
		}

		int boxW = 132;
		int boxH = 38;
		this.lastW = boxW;
		this.lastH = boxH;

		float s = getHudScale();
		context.getMatrices().pushMatrix();
		context.getMatrices().translate((float) hudX, (float) hudY);
		context.getMatrices().scale(s, s);

		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(150, 16, 16, 24));
		}
		String clipped = mc.textRenderer.trimToWidth(name, boxW - 10);
		context.drawText(mc.textRenderer, clipped, 5, 4, 0xFFFFFFFF, shadow.isEnabled());

		String stats = String.format(Locale.ROOT, "%.1f/%.0f HP | Armor: %d", hp, maxHp, armor);
		context.drawText(mc.textRenderer, stats, 5, 15, 0xFFD1D5DB, shadow.isEnabled());

		float ratio = MathUtil.clamp(hp / maxHp, 0f, 1f);
		int barW = boxW - 10;
		context.fill(5, 28, 5 + barW, 33, 0xFF1F2937);
		context.fill(5, 28, 5 + Math.round(barW * ratio), 33, accent.getArgb());

		context.getMatrices().popMatrix();
	}
}
