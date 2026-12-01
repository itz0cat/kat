package com.itz0cat.kat.core;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.setting.ActionSetting;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.Setting;
import com.itz0cat.kat.setting.StringListSetting;
import com.itz0cat.kat.setting.StringSetting;
import com.itz0cat.kat.util.ChatUtil;
import com.itz0cat.kat.util.NotificationUtil;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
	protected final MinecraftClient mc = MinecraftClient.getInstance();

	private final String name;
	private final String description;
	private final Category category;
	private final KeybindSetting keybind;
	private final List<Setting<?>> settings = new ArrayList<>();

	private boolean enabled;
	private boolean favorite;
	private boolean tickInMenus;
	private boolean errorReported;
	private Runnable changeHook;

	protected Module(String name, String description, Category category) {
		this(name, description, category, KeybindSetting.NONE);
	}

	protected Module(String name, String description, Category category, int defaultKeyCode) {
		this.name = name;
		this.description = description;
		this.category = category;
		this.keybind = addSetting(new KeybindSetting("Keybind", "Toggle keybind for " + name, defaultKeyCode));
	}

	protected <S extends Setting<?>> S addSetting(S setting) {
		setting.setOnChange(this::notifyChange);
		settings.add(setting);
		return setting;
	}

	protected BoolSetting bool(String name, String description, boolean def) {
		return addSetting(new BoolSetting(name, description, def));
	}

	protected NumberSetting number(String name, String description, double def, double min, double max, double step) {
		return addSetting(new NumberSetting(name, description, def, min, max, step));
	}

	protected <E extends Enum<E>> EnumSetting<E> enumSetting(String name, String description, E def) {
		return addSetting(new EnumSetting<>(name, description, def));
	}

	protected ColorSetting color(String name, String description, int defaultArgb) {
		return addSetting(new ColorSetting(name, description, defaultArgb));
	}

	protected StringSetting string(String name, String description, String def) {
		return addSetting(new StringSetting(name, description, def));
	}

	protected StringListSetting stringList(String name, String description, List<String> def) {
		return addSetting(new StringListSetting(name, description, def));
	}

	protected ActionSetting action(String name, String description, Runnable runnable) {
		return addSetting(new ActionSetting(name, description, runnable));
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public KeybindSetting getKeybind() {
		return keybind;
	}

	public List<Setting<?>> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	public boolean isEnabled() {
		return enabled;
	}

	public boolean isFavorite() {
		return favorite;
	}

	public void setFavorite(boolean favorite) {
		if (this.favorite != favorite) {
			this.favorite = favorite;
			notifyChange();
		}
	}

	public void toggleFavorite() {
		setFavorite(!favorite);
	}

	public boolean shouldTickInMenus() {
		return tickInMenus;
	}

	protected void setTickInMenus(boolean tickInMenus) {
		this.tickInMenus = tickInMenus;
	}

	public void setChangeHook(Runnable changeHook) {
		this.changeHook = changeHook;
	}

	protected void notifyChange() {
		if (changeHook != null) {
			changeHook.run();
		}
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public void setEnabled(boolean nextState) {
		setEnabled(nextState, true);
	}

	public void setEnabled(boolean nextState, boolean announce) {
		if (this.enabled == nextState) {
			return;
		}
		this.enabled = nextState;
		try {
			if (nextState) {
				errorReported = false;
				onEnable();
			} else {
				onDisable();
			}
		} catch (Throwable t) {
			this.enabled = false;
			failSafely(nextState ? "enable" : "disable", t);
			return;
		}
		if (announce) {
			NotificationUtil.notify(
				NotificationUtil.Kind.TOGGLE,
				name,
				nextState ? "Enabled" : "Disabled"
			);
		}
		notifyChange();
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	protected void onTick() {
	}

	public void onHudRender(DrawContext context, RenderTickCounter tickCounter) {
	}

	public void onWorldRender(WorldRenderContext context) {
	}

	public final void safeTick() {
		if (!enabled) {
			return;
		}
		try {
			onTick();
		} catch (Throwable t) {
			failSafely("tick", t);
		}
	}

	public final void safeHudRender(DrawContext context, RenderTickCounter tickCounter) {
		if (!enabled) {
			return;
		}
		try {
			onHudRender(context, tickCounter);
		} catch (Throwable t) {
			failSafely("HUD render", t);
		}
	}

	public final void safeWorldRender(WorldRenderContext context) {
		if (!enabled) {
			return;
		}
		try {
			onWorldRender(context);
		} catch (Throwable t) {
			failSafely("world render", t);
		}
	}

	protected void failSafely(String phase, Throwable t) {
		KatClient.LOGGER.error("Module '{}' threw an exception during {}: {}", name, phase, t.getMessage(), t);
		if (this.enabled) {
			this.enabled = false;
			try {
				onDisable();
			} catch (Throwable ignored) {
			}
			notifyChange();
		}
		if (!errorReported) {
			errorReported = true;
			ChatUtil.error(name + " disabled due to an error (" + t.getClass().getSimpleName() + ").");
			NotificationUtil.error("Module Error: " + name, "Disabled safely. Check logs for details.");
		}
	}

	protected boolean isPlayerReady() {
		return mc != null && mc.player != null && mc.world != null;
	}
}
