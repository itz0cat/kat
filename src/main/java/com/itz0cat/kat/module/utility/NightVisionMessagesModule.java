package com.itz0cat.kat.module.utility;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.util.ChatUtil;
import com.itz0cat.kat.util.NotificationUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class NightVisionMessagesModule extends Module {
	private boolean hadNightVision;
	private boolean warnedLow;

	public NightVisionMessagesModule() {
		super("Night Vision Messages", "Notifies you when Night Vision activates, drops below 10s, or ends", Category.UTILITY);
	}

	@Override
	protected void onDisable() {
		hadNightVision = false;
		warnedLow = false;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			return;
		}
		StatusEffectInstance nv = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
		boolean has = nv != null;
		if (has && !hadNightVision) {
			warnedLow = false;
			NotificationUtil.info("Night Vision", "Active");
			ChatUtil.info("Night Vision activated.");
		} else if (has && !nv.isInfinite() && nv.getDuration() <= 200 && !warnedLow) {
			warnedLow = true;
			NotificationUtil.warn("Night Vision", "Expiring in 10 seconds");
		} else if (!has && hadNightVision) {
			NotificationUtil.warn("Night Vision", "Expired");
			ChatUtil.info("Night Vision expired.");
		}
		hadNightVision = has;
	}
}
