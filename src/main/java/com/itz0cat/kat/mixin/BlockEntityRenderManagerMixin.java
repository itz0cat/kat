package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.world.EntityCullerModule;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderManager.class)
public class BlockEntityRenderManagerMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private <S extends BlockEntityRenderState> void kat$cullDistantSigns(S state, MatrixStack matrices,
																			 OrderedRenderCommandQueue queue,
																			 CameraRenderState camera, CallbackInfo ci) {
		if (state == null) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		EntityCullerModule culler = kat.getModuleManager().get(EntityCullerModule.class);
		if (culler != null && culler.shouldCullBlockEntity(state.type, state.pos)) {
			ci.cancel();
		}
	}
}
