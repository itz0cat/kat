package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ZoomModule extends Module {
	public enum Mode {
		HOLD_KEY,
		TOGGLE_KEY,
		ALWAYS_ON
	}

	private final EnumSetting<Mode> mode = enumSetting("Mode", "How zoom is activated (ALWAYS_ON is ideal for touch)", Mode.HOLD_KEY);
	private final KeybindSetting zoomKey = addSetting(new KeybindSetting("Zoom Key", "Key to hold/toggle zoom", GLFW.GLFW_KEY_C));
	private final NumberSetting zoomFactor = number("Zoom Factor", "Zoom magnification level", 4.0, 1.5, 12.0, 0.5);
	private final BoolSetting scrollZoom = bool("Scroll Zoom", "Adjust zoom level with mouse scroll wheel", true);
	private final BoolSetting smooth = bool("Smooth", "Smooth FOV transition", true);
	private final BoolSetting cinematicCamera = bool("Cinematic Camera", "Enable smooth camera while zoomed in", false);

	private boolean toggleActive;
	private boolean prevKeyDown;
	private boolean wasZooming;
	private boolean prevSmoothCamera;
	private float currentFovScale = 1.0f;
	private float scrollOffset;

	public ZoomModule() {
		super("Zoom", "Smoothly zooms camera FOV with scroll support", Category.MOVEMENT);
		setEnabled(true, false);
	}

	@Override
	protected void onDisable() {
		toggleActive = false;
		scrollOffset = 0f;
		currentFovScale = 1.0f;
		restoreCinematic();
	}

	@Override
	protected void onTick() {
		if (mc == null || mc.getWindow() == null) {
			return;
		}
		boolean keyDown = zoomKey.isBound() && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), zoomKey.get());
		if (mode.get() == Mode.TOGGLE_KEY && keyDown && !prevKeyDown) {
			toggleActive = !toggleActive;
		}
		prevKeyDown = keyDown;

		boolean zooming = isZooming();
		if (zooming && !wasZooming) {
			scrollOffset = 0f;
			if (mc.options != null) {
				prevSmoothCamera = mc.options.smoothCameraEnabled;
				if (cinematicCamera.isEnabled()) {
					mc.options.smoothCameraEnabled = true;
				}
			}
		} else if (!zooming && wasZooming) {
			scrollOffset = 0f;
			restoreCinematic();
		} else if (zooming && mc.options != null && cinematicCamera.isEnabled()) {
			mc.options.smoothCameraEnabled = true;
		}
		wasZooming = zooming;
	}

	private void restoreCinematic() {
		if (wasZooming && mc != null && mc.options != null) {
			mc.options.smoothCameraEnabled = prevSmoothCamera;
		}
		wasZooming = false;
	}

	public boolean isZooming() {
		if (!isEnabled() || mc == null || mc.currentScreen != null) {
			return false;
		}
		return switch (mode.get()) {
			case ALWAYS_ON -> true;
			case TOGGLE_KEY -> toggleActive;
			case HOLD_KEY -> zoomKey.isBound() && mc.getWindow() != null && InputUtil.isKeyPressed(mc.getWindow(), zoomKey.get());
		};
	}

	public boolean onScroll(double vertical) {
		if (!scrollZoom.isEnabled() || !isZooming()) {
			return false;
		}
		scrollOffset = MathUtil.clamp(scrollOffset + (float) vertical * 0.6f, -2.5f, 8.0f);
		return true;
	}

	public float applyFov(float vanillaFov) {
		boolean zooming = isZooming();
		double effectiveMag = MathUtil.clamp(zoomFactor.get() + scrollOffset, 1.2, 20.0);
		float targetScale = zooming ? (float) (1.0 / effectiveMag) : 1.0f;
		if (smooth.isEnabled()) {
			currentFovScale = MathUtil.lerp(currentFovScale, targetScale, 0.25f);
			if (Math.abs(currentFovScale - targetScale) < 0.002f) {
				currentFovScale = targetScale;
			}
		} else {
			currentFovScale = targetScale;
		}
		if (Math.abs(currentFovScale - 1.0f) < 0.001f) {
			return vanillaFov;
		}
		return vanillaFov * currentFovScale;
	}
}
