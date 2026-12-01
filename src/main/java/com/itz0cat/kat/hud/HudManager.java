package com.itz0cat.kat.hud;

import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HudManager {
	private final Map<String, HudElement> elements = new LinkedHashMap<>();
	private boolean snapToGrid = true;
	private int gridSize = 4;

	public void register(HudElement element) {
		if (element != null) {
			elements.put(element.getHudId(), element);
		}
	}

	public List<HudElement> getElements() {
		return Collections.unmodifiableList(new ArrayList<>(elements.values()));
	}

	public HudElement getById(String id) {
		return elements.get(id);
	}

	public boolean isSnapToGrid() {
		return snapToGrid;
	}

	public void setSnapToGrid(boolean snapToGrid) {
		this.snapToGrid = snapToGrid;
	}

	public int getGridSize() {
		return gridSize;
	}

	public void setGridSize(int gridSize) {
		this.gridSize = MathUtil.clamp(gridSize, 1, 32);
	}

	public int snapCoordinate(int coord) {
		return snapToGrid ? MathUtil.snapToGrid(coord, gridSize) : coord;
	}

	public void resetAll() {
		for (HudElement element : elements.values()) {
			element.resetHudPosition();
		}
	}

	public void renderAll(DrawContext context, RenderTickCounter tickCounter) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.options == null || client.options.hudHidden) {
			return;
		}
		if (client.player == null || client.world == null) {
			return;
		}
		for (HudElement element : elements.values()) {
			if (element.isHudActive()) {
				try {
					element.renderHud(context, tickCounter, false);
				} catch (Throwable ignored) {
					// Safety isolation is handled per-module in Module.safeHudRender if needed
				}
			}
		}
	}
}
