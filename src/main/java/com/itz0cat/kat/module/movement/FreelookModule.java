package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class FreelookModule extends Module {
	public enum Mode {
		HOLD_KEY,
		TOGGLE_KEY,
		ALWAYS_ON
	}

	private final EnumSetting<Mode> mode = enumSetting("Mode", "Activation mode (ALWAYS_ON or TOGGLE_KEY works well for touch)", Mode.HOLD_KEY);
	private final KeybindSetting freelookKey = addSetting(new KeybindSetting("Freelook Key", "Key to hold/toggle freelook", GLFW.GLFW_KEY_V));

	private boolean toggleActive;
	private boolean prevKeyDown;
	private boolean wasActive;
	private float cameraYaw;
	private float cameraPitch;

	public FreelookModule() {
		super("Freelook", "Rotate camera independently from your player body", Category.MOVEMENT);
	}

	@Override
	protected void onDisable() {
		toggleActive = false;
		wasActive = false;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady() || mc.getWindow() == null) {
			wasActive = false;
			return;
		}
		boolean keyDown = freelookKey.isBound() && mc.currentScreen == null && InputUtil.isKeyPressed(mc.getWindow(), freelookKey.get());
		if (mode.get() == Mode.TOGGLE_KEY && keyDown && !prevKeyDown) {
			toggleActive = !toggleActive;
		}
		prevKeyDown = keyDown;

		boolean active = isActive();
		if (active && !wasActive) {
			cameraYaw = mc.player.getYaw();
			cameraPitch = mc.player.getPitch();
		}
		wasActive = active;
	}

	public boolean isActive() {
		if (!isEnabled() || !isPlayerReady() || mc.currentScreen != null) {
			return false;
		}
		return switch (mode.get()) {
			case ALWAYS_ON -> true;
			case TOGGLE_KEY -> toggleActive;
			case HOLD_KEY -> freelookKey.isBound() && mc.getWindow() != null && InputUtil.isKeyPressed(mc.getWindow(), freelookKey.get());
		};
	}

	public void addLookDelta(double cursorDeltaX, double cursorDeltaY) {
		if (!wasActive && isPlayerReady()) {
			cameraYaw = mc.player.getYaw();
			cameraPitch = mc.player.getPitch();
			wasActive = true;
		}
		cameraYaw += (float) (cursorDeltaX * 0.15);
		cameraPitch = MathUtil.clamp(cameraPitch + (float) (cursorDeltaY * 0.15), -90.0f, 90.0f);
	}

	public float getCameraYaw() {
		return cameraYaw;
	}

	public float getCameraPitch() {
		return cameraPitch;
	}
}
