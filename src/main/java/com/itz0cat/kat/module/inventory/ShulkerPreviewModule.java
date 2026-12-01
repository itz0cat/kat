package com.itz0cat.kat.module.inventory;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.collection.DefaultedList;

import java.util.Optional;

public class ShulkerPreviewModule extends Module {
	public ShulkerPreviewModule() {
		super("Shulker Preview", "Shows a 9x3 grid preview of a shulker box's contents in tooltips", Category.INVENTORY);
		setEnabled(true, false);
	}

	public Optional<ShulkerTooltipData> buildTooltip(ItemStack stack) {
		if (!isEnabled() || stack == null || stack.isEmpty()) {
			return Optional.empty();
		}
		if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof ShulkerBoxBlock)) {
			return Optional.empty();
		}
		ContainerComponent container = stack.get(DataComponentTypes.CONTAINER);
		if (container == null) {
			return Optional.empty();
		}
		DefaultedList<ItemStack> items = DefaultedList.ofSize(27, ItemStack.EMPTY);
		container.copyTo(items);
		return Optional.of(new ShulkerTooltipData(items));
	}
}
