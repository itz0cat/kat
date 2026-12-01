package com.itz0cat.kat.util;

import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class WorldRenderHelper {
	private WorldRenderHelper() {
	}

	public static void drawLine(MatrixStack matrices, VertexConsumer vc,
								float x1, float y1, float z1,
								float x2, float y2, float z2,
								int argb, float lineWidth) {
		int a = (argb >>> 24) & 0xFF;
		int r = (argb >>> 16) & 0xFF;
		int g = (argb >>> 8) & 0xFF;
		int b = argb & 0xFF;
		float dx = x2 - x1;
		float dy = y2 - y1;
		float dz = z2 - z1;
		float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		float nx = len > 1e-5f ? dx / len : 0f;
		float ny = len > 1e-5f ? dy / len : 1f;
		float nz = len > 1e-5f ? dz / len : 0f;
		MatrixStack.Entry entry = matrices.peek();
		Matrix4f mat = entry.getPositionMatrix();
		vc.vertex(mat, x1, y1, z1).color(r, g, b, a).normal(entry, nx, ny, nz).lineWidth(lineWidth);
		vc.vertex(mat, x2, y2, z2).color(r, g, b, a).normal(entry, nx, ny, nz).lineWidth(lineWidth);
	}

	public static void drawBoxOutline(MatrixStack matrices, VertexConsumerProvider consumers,
									  double minX, double minY, double minZ,
									  double maxX, double maxY, double maxZ,
									  int argb, float lineWidth) {
		VertexConsumer vc = consumers.getBuffer(RenderLayers.lines());
		float x1 = (float) minX, y1 = (float) minY, z1 = (float) minZ;
		float x2 = (float) maxX, y2 = (float) maxY, z2 = (float) maxZ;
		// Bottom face
		drawLine(matrices, vc, x1, y1, z1, x2, y1, z1, argb, lineWidth);
		drawLine(matrices, vc, x2, y1, z1, x2, y1, z2, argb, lineWidth);
		drawLine(matrices, vc, x2, y1, z2, x1, y1, z2, argb, lineWidth);
		drawLine(matrices, vc, x1, y1, z2, x1, y1, z1, argb, lineWidth);
		// Top face
		drawLine(matrices, vc, x1, y2, z1, x2, y2, z1, argb, lineWidth);
		drawLine(matrices, vc, x2, y2, z1, x2, y2, z2, argb, lineWidth);
		drawLine(matrices, vc, x2, y2, z2, x1, y2, z2, argb, lineWidth);
		drawLine(matrices, vc, x1, y2, z2, x1, y2, z1, argb, lineWidth);
		// Pillars
		drawLine(matrices, vc, x1, y1, z1, x1, y2, z1, argb, lineWidth);
		drawLine(matrices, vc, x2, y1, z1, x2, y2, z1, argb, lineWidth);
		drawLine(matrices, vc, x2, y1, z2, x2, y2, z2, argb, lineWidth);
		drawLine(matrices, vc, x1, y1, z2, x1, y2, z2, argb, lineWidth);
	}

	public static void drawTopQuad(MatrixStack matrices, VertexConsumerProvider consumers,
								   double minX, double y, double minZ,
								   double maxX, double maxZ, int argb) {
		VertexConsumer vc = consumers.getBuffer(RenderLayers.debugQuads());
		int a = (argb >>> 24) & 0xFF;
		int r = (argb >>> 16) & 0xFF;
		int g = (argb >>> 8) & 0xFF;
		int b = argb & 0xFF;
		Matrix4f mat = matrices.peek().getPositionMatrix();
		float fy = (float) y;
		vc.vertex(mat, (float) minX, fy, (float) minZ).color(r, g, b, a);
		vc.vertex(mat, (float) minX, fy, (float) maxZ).color(r, g, b, a);
		vc.vertex(mat, (float) maxX, fy, (float) maxZ).color(r, g, b, a);
		vc.vertex(mat, (float) maxX, fy, (float) minZ).color(r, g, b, a);
	}

	public static void drawBoxFilled(MatrixStack matrices, VertexConsumerProvider consumers,
									 double minX, double minY, double minZ,
									 double maxX, double maxY, double maxZ,
									 int argb) {
		VertexConsumer vc = consumers.getBuffer(RenderLayers.debugQuads());
		int a = (argb >>> 24) & 0xFF;
		int r = (argb >>> 16) & 0xFF;
		int g = (argb >>> 8) & 0xFF;
		int b = argb & 0xFF;
		Matrix4f m = matrices.peek().getPositionMatrix();
		float x1 = (float) minX, y1 = (float) minY, z1 = (float) minZ;
		float x2 = (float) maxX, y2 = (float) maxY, z2 = (float) maxZ;

		// Top (+Y)
		vc.vertex(m, x1, y2, z1).color(r, g, b, a);
		vc.vertex(m, x1, y2, z2).color(r, g, b, a);
		vc.vertex(m, x2, y2, z2).color(r, g, b, a);
		vc.vertex(m, x2, y2, z1).color(r, g, b, a);
		// Bottom (-Y)
		vc.vertex(m, x1, y1, z1).color(r, g, b, a);
		vc.vertex(m, x2, y1, z1).color(r, g, b, a);
		vc.vertex(m, x2, y1, z2).color(r, g, b, a);
		vc.vertex(m, x1, y1, z2).color(r, g, b, a);
		// North (-Z)
		vc.vertex(m, x1, y1, z1).color(r, g, b, a);
		vc.vertex(m, x1, y2, z1).color(r, g, b, a);
		vc.vertex(m, x2, y2, z1).color(r, g, b, a);
		vc.vertex(m, x2, y1, z1).color(r, g, b, a);
		// South (+Z)
		vc.vertex(m, x1, y1, z2).color(r, g, b, a);
		vc.vertex(m, x2, y1, z2).color(r, g, b, a);
		vc.vertex(m, x2, y2, z2).color(r, g, b, a);
		vc.vertex(m, x1, y2, z2).color(r, g, b, a);
		// West (-X)
		vc.vertex(m, x1, y1, z1).color(r, g, b, a);
		vc.vertex(m, x1, y1, z2).color(r, g, b, a);
		vc.vertex(m, x1, y2, z2).color(r, g, b, a);
		vc.vertex(m, x1, y2, z1).color(r, g, b, a);
		// East (+X)
		vc.vertex(m, x2, y1, z1).color(r, g, b, a);
		vc.vertex(m, x2, y2, z1).color(r, g, b, a);
		vc.vertex(m, x2, y2, z2).color(r, g, b, a);
		vc.vertex(m, x2, y1, z2).color(r, g, b, a);
	}
}
