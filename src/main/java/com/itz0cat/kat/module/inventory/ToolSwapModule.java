package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class ToolSwapModule extends Module {
	private final BoolSetting swapBack = bool("Swap Back", "Return to previous hotbar slot after breaking finishes", true);

	private int previousSlot = -1;
	private boolean wasBreaking;

	public ToolSwapModule() {
		super("Tool Swap", "Automatically selects the fastest hotbar tool when mining a block", Category.INVENTORY);
	}

	@Override
	protected void onDisable() {
		previousSlot = -1;
		wasBreaking = false;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.interactionManager == null) {
			return;
		}
		boolean breaking = mc.interactionManager.isBreakingBlock() && mc.crosshairTarget instanceof BlockHitResult;
		if (breaking && mc.crosshairTarget instanceof BlockHitResult bhr && mc.crosshairTarget.getType() == HitResult.Type.BLOCK) {
			BlockState state = mc.world.getBlockState(bhr.getBlockPos());
			if (!state.isAir()) {
				if (!wasBreaking) {
					previousSlot = mc.player.getInventory().getSelectedSlot();
				}
				int bestSlot = findBestToolSlot(state);
				if (bestSlot >= 0 && bestSlot != mc.player.getInventory().getSelectedSlot()) {
					mc.player.getInventory().setSelectedSlot(bestSlot);
				}
			}
		} else if (wasBreaking && swapBack.isEnabled() && previousSlot >= 0 && previousSlot < 9) {
			mc.player.getInventory().setSelectedSlot(previousSlot);
			previousSlot = -1;
		}
		wasBreaking = breaking;
	}

	private int findBestToolSlot(BlockState state) {
		int currentSlot = mc.player.getInventory().getSelectedSlot();
		float bestSpeed = mc.player.getInventory().getStack(currentSlot).getMiningSpeedMultiplier(state);
		int bestSlot = currentSlot;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = mc.player.getInventory().getStack(i);
			if (stack.isEmpty()) {
				continue;
			}
			float speed = stack.getMiningSpeedMultiplier(state);
			if (speed > bestSpeed + 0.01f) {
				bestSpeed = speed;
				bestSlot = i;
			}
		}
		return bestSlot;
	}
}
