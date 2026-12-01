package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.InventoryUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

public class ArmorHotswapHudModule extends HudModule {
	public ArmorHotswapHudModule() {
		super("Armor Hotswap HUD", "Shows spare armor pieces in your hotbar ready for hotswapping", 220, 6);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		if (mc == null || mc.textRenderer == null) {
			return;
		}
		List<ItemStack> hotbarArmor = new ArrayList<>();
		if (isPlayerReady()) {
			for (int i = 0; i < 9; i++) {
				ItemStack stack = mc.player.getInventory().getStack(i);
				if (InventoryUtil.getArmorSlot(stack) != null) {
					hotbarArmor.add(stack);
				}
			}
		} else if (preview) {
			hotbarArmor.add(new ItemStack(Items.NETHERITE_CHESTPLATE));
			hotbarArmor.add(new ItemStack(Items.ELYTRA));
		}

		if (hotbarArmor.isEmpty()) {
			return;
		}
		int boxW = hotbarArmor.size() * 18 + 6;
		int boxH = 22;
		this.lastWidth = Math.max(24, boxW);
		this.lastHeight = boxH;

		beginScaled(context);
		if (background.isEnabled()) {
			context.fill(0, 0, boxW, boxH, ColorUtil.argb(135, 16, 16, 24));
		}
		int x = 3;
		for (ItemStack stack : hotbarArmor) {
			context.drawItem(stack, x, 3);
			context.drawStackOverlay(mc.textRenderer, stack, x, 3);
			x += 18;
		}
		endScaled(context);
	}
}
