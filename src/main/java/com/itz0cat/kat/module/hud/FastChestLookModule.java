package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.LockableContainerBlockEntity;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.ArrayList;
import java.util.List;

public class FastChestLookModule extends HudModule {
	public FastChestLookModule() {
		super("Fast Chest Look", "Shows item and stack counts when looking at client-known containers", 220, 34);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (!isPlayerReady()) {
			if (preview) {
				drawTextBox(context, List.of("Chest: 12 stacks (412 items)"));
			}
			return;
		}
		if (!(mc.crosshairTarget instanceof BlockHitResult bhr) || mc.crosshairTarget.getType() != HitResult.Type.BLOCK) {
			if (preview) {
				drawTextBox(context, List.of("Chest: 12 stacks (412 items)"));
			}
			return;
		}
		BlockEntity be = mc.world.getBlockEntity(bhr.getBlockPos());
		if (!(be instanceof LockableContainerBlockEntity container)) {
			if (preview) {
				drawTextBox(context, List.of("Chest: 12 stacks (412 items)"));
			}
			return;
		}
		int nonEmptyStacks = 0;
		int totalItems = 0;
		for (int i = 0; i < container.size(); i++) {
			ItemStack s = container.getStack(i);
			if (!s.isEmpty()) {
				nonEmptyStacks++;
				totalItems += s.getCount();
			}
		}
		List<String> lines = new ArrayList<>();
		String title = container.getDisplayName().getString();
		lines.add(title + ": " + nonEmptyStacks + "/" + container.size() + " slots (" + totalItems + " items)");
		drawTextBox(context, lines);
	}
}
