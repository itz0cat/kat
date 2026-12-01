package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.world.ParticleLimiterModule;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleTextureSheet;
import net.minecraft.particle.ParticleEffect;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Queue;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
	@Shadow
	@Final
	private Map<ParticleTextureSheet, Queue<Particle>> particles;

	@Unique
	private int kat$countParticles() {
		int total = 0;
		if (particles != null) {
			for (Queue<Particle> q : particles.values()) {
				total += q.size();
			}
		}
		return total;
	}

	@Inject(
		method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
		at = @At("HEAD"),
		cancellable = true
	)
	private void kat$limitEffectParticles(ParticleEffect parameters, double x, double y, double z,
										  double velocityX, double velocityY, double velocityZ,
										  CallbackInfoReturnable<Particle> cir) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ParticleLimiterModule limiter = kat.getModuleManager().get(ParticleLimiterModule.class);
		if (limiter != null && limiter.shouldBlockParticle(parameters, kat$countParticles())) {
			cir.setReturnValue(null);
		}
	}

	@Inject(method = "addParticle(Lnet/minecraft/client/particle/Particle;)V", at = @At("HEAD"), cancellable = true)
	private void kat$limitRawParticles(Particle particle, CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ParticleLimiterModule limiter = kat.getModuleManager().get(ParticleLimiterModule.class);
		if (limiter != null && limiter.isEnabled() && kat$countParticles() >= limiter.getMaxParticles()) {
			ci.cancel();
		}
	}
}
