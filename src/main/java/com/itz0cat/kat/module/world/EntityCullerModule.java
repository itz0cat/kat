package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;

public class EntityCullerModule extends Module {
	private final NumberSetting maxDistance = number("Max Distance", "Skip rendering decorative objects beyond this distance", 24, 8, 64, 4);
	private final BoolSetting cullItemFrames = bool("Cull Item Frames", "Skip distant item frames", true);
	private final BoolSetting cullArmorStands = bool("Cull Armor Stands", "Skip distant armor stands", true);
	private final BoolSetting cullSigns = bool("Cull Signs", "Skip distant signs", true);

	public EntityCullerModule() {
		super("Entity Culler", "Skips rendering distant item frames, signs, and armor stands for FPS", Category.WORLD);
	}

	public boolean shouldCullEntity(Entity entity) {
		if (!isEnabled() || entity == null || mc == null || mc.player == null) {
			return false;
		}
		boolean targetType = (cullItemFrames.isEnabled() && entity instanceof ItemFrameEntity)
			|| (cullArmorStands.isEnabled() && entity instanceof ArmorStandEntity);
		if (!targetType) {
			return false;
		}
		double maxSq = maxDistance.get() * maxDistance.get();
		return entity.squaredDistanceTo(mc.player) > maxSq;
	}

	public boolean shouldCullBlockEntity(BlockEntityType<?> type, net.minecraft.util.math.BlockPos pos) {
		if (!isEnabled() || !cullSigns.isEnabled() || pos == null || mc == null || mc.player == null) {
			return false;
		}
		if (type != BlockEntityType.SIGN && type != BlockEntityType.HANGING_SIGN) {
			return false;
		}
		double maxSq = maxDistance.get() * maxDistance.get();
		return mc.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > maxSq;
	}
}
