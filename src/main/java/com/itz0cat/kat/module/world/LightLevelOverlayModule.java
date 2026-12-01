package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.WorldRenderHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

import java.util.ArrayList;
import java.util.List;

public class LightLevelOverlayModule extends Module {
	private final NumberSetting radius = number("Radius", "Scan radius around player", 6, 3, 10, 1);
	private final BoolSetting showSafeGreen = bool("Show Safe Blocks", "Also tint well-lit blocks green", false);

	private record Spot(BlockPos pos, int blockLight) {
	}

	private final List<Spot> spots = new ArrayList<>();
	private int tickCounter;

	public LightLevelOverlayModule() {
		super("Light Level Overlay", "Highlights nearby block surfaces where mobs can spawn", Category.WORLD);
	}

	@Override
	protected void onDisable() {
		spots.clear();
		tickCounter = 0;
	}

	@Override
	protected void onTick() {
		if (!isPlayerReady()) {
			spots.clear();
			return;
		}
		if (tickCounter++ % 5 != 0) {
			return;
		}
		spots.clear();
		BlockPos origin = mc.player.getBlockPos();
		int r = radius.asInt();
		BlockPos.Mutable mut = new BlockPos.Mutable();
		BlockPos.Mutable above = new BlockPos.Mutable();

		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				for (int dy = -3; dy <= 3; dy++) {
					mut.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
					BlockState state = mc.world.getBlockState(mut);
					if (state.isAir() || !state.isSideSolidFullSquare(mc.world, mut, Direction.UP)) {
						continue;
					}
					above.set(mut.getX(), mut.getY() + 1, mut.getZ());
					BlockState aboveState = mc.world.getBlockState(above);
					if (aboveState.isOpaqueFullCube()) {
						continue;
					}
					int blockLight = mc.world.getLightLevel(LightType.BLOCK, above);
					if (blockLight == 0 || (blockLight <= 7) || showSafeGreen.isEnabled()) {
						spots.add(new Spot(mut.toImmutable(), blockLight));
					}
				}
			}
		}
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		if (!isPlayerReady() || spots.isEmpty()) {
			return;
		}
		var cam = context.worldState().cameraRenderState;
		if (cam == null || !cam.initialized || cam.pos == null) {
			return;
		}
		Vec3d camPos = cam.pos;
		for (Spot spot : spots) {
			int col;
			if (spot.blockLight() == 0) {
				col = 0x88EF4444; // Red: mobs spawn anytime
			} else if (spot.blockLight() <= 7) {
				col = 0x66F59E0B; // Amber: low light
			} else {
				col = 0x4422C55E; // Green: safe
			}
			double x = spot.pos().getX() - camPos.x;
			double y = spot.pos().getY() + 1.015 - camPos.y;
			double z = spot.pos().getZ() - camPos.z;
			WorldRenderHelper.drawTopQuad(context.matrices(), context.consumers(),
				x + 0.08, y, z + 0.08, x + 0.92, z + 0.92, col);
		}
	}
}
