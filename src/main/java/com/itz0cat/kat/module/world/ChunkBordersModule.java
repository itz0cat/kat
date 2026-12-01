package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.WorldRenderHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.util.math.Vec3d;

public class ChunkBordersModule extends Module {
	private final NumberSetting chunkRadius = number("Chunk Radius", "Extra chunk rings around current chunk", 0, 0, 2, 1);
	private final NumberSetting yRange = number("Y Range", "Vertical height above/below player", 24, 8, 64, 4);
	private final ColorSetting lineColor = color("Line Color", "Chunk border line color", 0xFF38BDF8);
	private final ColorSetting subColor = color("Subgrid Color", "Inner 4-block grid line color", 0xAA22C55E);

	public ChunkBordersModule() {
		super("Chunk Borders", "Renders chunk boundary lines around the player", Category.WORLD);
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		if (!isPlayerReady()) {
			return;
		}
		var cam = context.worldState().cameraRenderState;
		if (cam == null || !cam.initialized || cam.pos == null) {
			return;
		}
		Vec3d camPos = cam.pos;
		int pcx = mc.player.getBlockX() >> 4;
		int pcz = mc.player.getBlockZ() >> 4;
		int radius = chunkRadius.asInt();
		int yr = yRange.asInt();
		double minY = Math.floor(mc.player.getY()) - yr;
		double maxY = Math.floor(mc.player.getY()) + yr;

		VertexConsumer vc = context.consumers().getBuffer(RenderLayers.lines());
		int mainCol = lineColor.getArgb();
		int innerCol = subColor.getArgb();

		for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
			for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
				double x0 = (cx << 4) - camPos.x;
				double z0 = (cz << 4) - camPos.z;
				double x1 = x0 + 16.0;
				double z1 = z0 + 16.0;
				float y0 = (float) (minY - camPos.y);
				float y1 = (float) (maxY - camPos.y);

				// Vertical chunk corner & 4-block edge pillars
				for (int step = 0; step <= 16; step += 4) {
					int col = (step == 0 || step == 16) ? mainCol : innerCol;
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) (x0 + step), y0, (float) z0, (float) (x0 + step), y1, (float) z0, col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) (x0 + step), y0, (float) z1, (float) (x0 + step), y1, (float) z1, col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x0, y0, (float) (z0 + step), (float) x0, y1, (float) (z0 + step), col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x1, y0, (float) (z0 + step), (float) x1, y1, (float) (z0 + step), col, 1.5f);
				}

				// Horizontal rings every 4 blocks
				for (double wy = Math.floor(minY / 4.0) * 4.0; wy <= maxY; wy += 4.0) {
					float ry = (float) (wy - camPos.y);
					int col = (((int) wy) % 16 == 0) ? mainCol : innerCol;
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x0, ry, (float) z0, (float) x1, ry, (float) z0, col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x1, ry, (float) z0, (float) x1, ry, (float) z1, col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x1, ry, (float) z1, (float) x0, ry, (float) z1, col, 1.5f);
					WorldRenderHelper.drawLine(context.matrices(), vc, (float) x0, ry, (float) z1, (float) x0, ry, (float) z0, col, 1.5f);
				}
			}
		}
	}
}
