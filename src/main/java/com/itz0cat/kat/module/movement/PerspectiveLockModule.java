package com.itz0cat.kat.module.movement;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import net.minecraft.client.option.Perspective;

public class PerspectiveLockModule extends Module {
	public PerspectiveLockModule() {
		super("Perspective Lock", "Skips the front-facing camera when cycling F5", Category.MOVEMENT);
	}

	@Override
	protected void onEnable() {
		if (mc != null && mc.options != null && mc.options.getPerspective() == Perspective.THIRD_PERSON_FRONT) {
			mc.options.setPerspective(Perspective.FIRST_PERSON);
		}
	}
}
