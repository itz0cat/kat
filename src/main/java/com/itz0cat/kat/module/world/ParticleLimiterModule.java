package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;

public class ParticleLimiterModule extends Module {
	private final NumberSetting maxParticles = number("Max Particles", "Maximum active particles allowed", 400, 50, 2000, 50);
	private final BoolSetting blockExplosions = bool("Filter Explosions", "Drop explosion particles", false);
	private final BoolSetting blockSmoke = bool("Filter Smoke", "Drop smoke particles", false);
	private final BoolSetting blockPortal = bool("Filter Portal", "Drop portal particles", false);

	public ParticleLimiterModule() {
		super("Particle Limiter", "Caps total particle count and filters noisy particle types", Category.WORLD);
	}

	public boolean shouldBlockParticle(ParticleEffect effect, int currentCount) {
		if (!isEnabled()) {
			return false;
		}
		if (currentCount >= maxParticles.asInt()) {
			return true;
		}
		if (effect != null) {
			String id = Registries.PARTICLE_TYPE.getId(effect.getType()).getPath();
			if (blockExplosions.isEnabled() && id.contains("explosion")) {
				return true;
			}
			if (blockSmoke.isEnabled() && id.contains("smoke")) {
				return true;
			}
			if (blockPortal.isEnabled() && id.contains("portal")) {
				return true;
			}
		}
		return false;
	}

	public int getMaxParticles() {
		return maxParticles.asInt();
	}
}
