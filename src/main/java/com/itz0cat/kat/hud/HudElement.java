package com.itz0cat.kat.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public interface HudElement {
	String getHudId();

	String getHudTitle();

	int getHudX();

	void setHudX(int x);

	int getHudY();

	void setHudY(int y);

	int getDefaultX();

	int getDefaultY();

	int getHudWidth();

	int getHudHeight();

	float getHudScale();

	void setHudScale(float scale);

	boolean isHudActive();

	void renderHud(DrawContext context, RenderTickCounter tickCounter, boolean preview);

	default void resetHudPosition() {
		setHudX(getDefaultX());
		setHudY(getDefaultY());
		setHudScale(1.0f);
	}
}
