package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.movement.AutoWalkModule;
import com.itz0cat.kat.module.movement.ToggleSneakModule;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public class KeyboardInputMixin extends Input {
	@Inject(method = "tick", at = @At("TAIL"))
	private void kat$applyMovementOverrides(CallbackInfo ci) {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		ToggleSneakModule toggleSneak = kat.getModuleManager().get(ToggleSneakModule.class);
		AutoWalkModule autoWalk = kat.getModuleManager().get(AutoWalkModule.class);

		boolean forceSneak = toggleSneak != null && toggleSneak.isSneakActive();
		boolean forceForward = autoWalk != null && autoWalk.isEnabled();

		if (!forceSneak && !forceForward) {
			return;
		}

		PlayerInput cur = this.playerInput;
		boolean fwd = cur.forward() || forceForward;
		boolean sneak = cur.sneak() || forceSneak;
		this.playerInput = new PlayerInput(
			fwd,
			cur.backward(),
			cur.left(),
			cur.right(),
			cur.jump(),
			sneak,
			cur.sprint()
		);
		if (forceForward && !cur.backward()) {
			this.movementVector = new Vec2f(this.movementVector.x, 1.0f);
		}
	}
}
