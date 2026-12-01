package com.itz0cat.kat.module.inventory;

import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipData;

import java.util.List;

public record ShulkerTooltipData(List<ItemStack> items) implements TooltipData {
}
