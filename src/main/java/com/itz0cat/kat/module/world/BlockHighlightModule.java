package com.itz0cat.kat.module.world;

import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.WorldRenderHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class BlockHighlightModule extends Module {
	private final ColorSetting outlineColor = color("Outline Color", "Block outline color", 0xFF8A5CF6);
	private final NumberSetting lineWidth = number("Thickness", "Outline line width", 2.5, 1.0, 6.0, 0.5);
	private final BoolSetting fillBlock = bool("Fill Face", "Draw translucent fill inside highlighted block", false);
	private final NumberSetting fillAlpha = number("Fill Alpha", "Fill opacity (0-200)", 45, 10, 200, 5);

	public BlockHighlightModule() {
		super("Block Highlight", "Customizes the targeted block outline color, thickness, and fill", Category.WORLD);
	}

	public boolean renderCustomOutline(WorldRenderContext context, OutlineRenderState state) {
		if (!isEnabled() || state == null || state.shape() == null || state.pos() == null) {
			return true; // keep vanilla
		}
		var cam = context.worldState().cameraRenderState;
		if (cam == null || !cam.initialized || cam.pos == null) {
			return true;
		}
		Vec3d camPos = cam.pos;
		BlockPos pos = state.pos();
		double ox = pos.getX() - camPos.x;
		double oy = pos.getY() - camPos.y;
		double oz = pos.getZ() - camPos.z;

		int col = outlineColor.getArgb();
		float lw = lineWidth.asFloat();
		VertexConsumer vc = context.consumers().getBuffer(RenderLayers.lines());
		state.shape().forEachEdge((minX, minY, minZ, maxX, maxY, maxZ) ->
			WorldRenderHelper.drawLine(
				context.matrices(), vc,
				(float) (ox + minX), (float) (oy + minY), (float) (oz + minZ),
				(float) (ox + maxX), (float) (oy + maxY), (float) (oz + maxZ),
				col, lw
			)
		);

		if (fillBlock.isEnabled()) {
			int fCol = ColorUtil.withAlpha(col, fillAlpha.asInt());
			for (Box box : state.shape().getBoundingBoxes()) {
				WorldRenderHelper.drawBoxFilled(
					context.matrices(), context.consumers(),
					ox + box.minX - 0.002, oy + box.minY - 0.002, oz + box.minZ - 0.002,
					ox + box.maxX + 0.002, oy + box.maxY + 0.002, oz + box.maxZ + 0.002,
					fCol
				);
			}
		}
		return false; // cancel vanilla outline
	}
}
