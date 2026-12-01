package com.itz0cat.kat.module.world;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.StringSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.NotificationUtil;
import com.itz0cat.kat.util.WorldRenderHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WaypointsModule extends Module {
	public record Waypoint(String name, double x, double y, double z, int color, String worldKey, String dimension) {
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type LIST_TYPE = new TypeToken<List<Waypoint>>() {}.getType();

	private final ColorSetting defaultColor = color("Default Color", "Color for newly created waypoints", 0xFF8A5CF6);
	private final BoolSetting showBeam = bool("Beacon Beam", "Draw vertical beacon beam at waypoints", true);
	private final NumberSetting labelScale = number("Label Scale", "Size of floating waypoint labels", 0.03, 0.01, 0.08, 0.01);
	private final StringSetting newWaypointName = string("Waypoint Name", "Name used by the Add Waypoint Here button", "Base");

	private final List<Waypoint> waypoints = new ArrayList<>();
	private Path storagePath;

	public WaypointsModule() {
		super("Waypoints", "Mark and render named beacon waypoints per world/server", Category.WORLD);
		setEnabled(true, false);
		loadWaypoints();
		action("Add Waypoint Here", "Tap to add a waypoint at your current coordinates", () -> addWaypointHere(newWaypointName.get()));
	}

	public Path getStoragePath() {
		if (storagePath == null) {
			try {
				storagePath = FabricLoader.getInstance().getConfigDir().resolve(KatClient.MOD_ID).resolve("waypoints.json");
			} catch (Throwable ignored) {
			}
		}
		return storagePath;
	}

	public void setStoragePathForTest(Path path) {
		this.storagePath = path;
	}

	public synchronized void loadWaypoints() {
		Path path = getStoragePath();
		if (path == null || !Files.exists(path)) {
			return;
		}
		try {
			String raw = Files.readString(path, StandardCharsets.UTF_8);
			List<Waypoint> loaded = GSON.fromJson(raw, LIST_TYPE);
			if (loaded != null) {
				waypoints.clear();
				waypoints.addAll(loaded);
			}
		} catch (Exception e) {
			KatClient.LOGGER.warn("Failed to load waypoints: {}", e.getMessage());
		}
	}

	public synchronized void saveWaypoints() {
		Path path = getStoragePath();
		if (path == null) {
			return;
		}
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(waypoints), StandardCharsets.UTF_8);
		} catch (Exception e) {
			KatClient.LOGGER.warn("Failed to save waypoints: {}", e.getMessage());
		}
	}

	public String getCurrentWorldKey() {
		if (mc == null) {
			return "global";
		}
		ServerInfo entry = mc.getCurrentServerEntry();
		if (entry != null && entry.address != null && !entry.address.isBlank()) {
			return "server:" + entry.address.toLowerCase(Locale.ROOT);
		}
		if (mc.isInSingleplayer() && mc.getServer() != null) {
			return "sp:" + mc.getServer().getSaveProperties().getLevelName();
		}
		return "global";
	}

	public String getCurrentDimension() {
		if (!isPlayerReady()) {
			return "minecraft:overworld";
		}
		return mc.world.getRegistryKey().getValue().toString();
	}

	public synchronized void addWaypointHere(String name) {
		if (!isPlayerReady() || name == null || name.isBlank()) {
			return;
		}
		addWaypoint(
			name.trim(),
			mc.player.getX(),
			mc.player.getY(),
			mc.player.getZ(),
			defaultColor.getArgb(),
			getCurrentWorldKey(),
			getCurrentDimension()
		);
	}

	public synchronized void addWaypoint(String name, double x, double y, double z, int colorArgb, String worldKey, String dimension) {
		waypoints.removeIf(w -> w.name().equalsIgnoreCase(name) && w.worldKey().equals(worldKey) && w.dimension().equals(dimension));
		waypoints.add(new Waypoint(name, x, y, z, colorArgb, worldKey, dimension));
		saveWaypoints();
		NotificationUtil.info("Waypoint Added", name);
	}

	public synchronized boolean removeWaypoint(String name) {
		if (name == null || name.isBlank()) {
			return false;
		}
		String wk = getCurrentWorldKey();
		boolean removed = waypoints.removeIf(w -> w.name().equalsIgnoreCase(name.trim()) && w.worldKey().equals(wk));
		if (removed) {
			saveWaypoints();
		}
		return removed;
	}

	public synchronized List<Waypoint> getVisibleWaypoints() {
		String wk = getCurrentWorldKey();
		String dim = getCurrentDimension();
		List<Waypoint> res = new ArrayList<>();
		for (Waypoint w : waypoints) {
			if (w.worldKey().equals(wk) && w.dimension().equals(dim)) {
				res.add(w);
			}
		}
		return res;
	}

	@Override
	public void onWorldRender(WorldRenderContext context) {
		if (!isPlayerReady()) {
			return;
		}
		List<Waypoint> visible = getVisibleWaypoints();
		if (visible.isEmpty()) {
			return;
		}
		var cam = context.worldState().cameraRenderState;
		if (cam == null || !cam.initialized || cam.pos == null) {
			return;
		}
		Vec3d camPos = cam.pos;
		MatrixStack matrices = context.matrices();
		VertexConsumerProvider consumers = context.consumers();
		if (matrices == null || consumers == null) {
			return;
		}

		for (Waypoint wp : visible) {
			double rx = wp.x() - camPos.x;
			double ry = wp.y() - camPos.y;
			double rz = wp.z() - camPos.z;
			double dist = Math.sqrt(rx * rx + ry * ry + rz * rz);

			if (showBeam.isEnabled()) {
				int beamCol = ColorUtil.withAlpha(wp.color(), 90);
				WorldRenderHelper.drawBoxFilled(matrices, consumers,
					rx - 0.18, ry, rz - 0.18,
					rx + 0.18, ry + 120.0, rz + 0.18,
					beamCol);
				WorldRenderHelper.drawBoxOutline(matrices, consumers,
					rx - 0.3, ry, rz - 0.3,
					rx + 0.3, ry + 2.0, rz + 0.3,
					ColorUtil.withAlpha(wp.color(), 220), 2.0f);
			}

			if (mc.textRenderer != null) {
				double scaleDist = Math.max(4.0, Math.min(80.0, dist));
				float s = labelScale.asFloat() * (float) (scaleDist / 10.0);
				matrices.push();
				matrices.translate(rx, ry + 2.6, rz);
				matrices.multiply(cam.orientation);
				matrices.scale(s, -s, s);
				String label = wp.name() + " (" + Math.round(dist) + "m)";
				float xOff = -mc.textRenderer.getWidth(label) / 2.0f;
				mc.textRenderer.draw(
					label,
					xOff,
					0f,
					0xFFFFFFFF,
					false,
					matrices.peek().getPositionMatrix(),
					consumers,
					TextRenderer.TextLayerType.SEE_THROUGH,
					0x80000000,
					LightmapTextureManager.MAX_LIGHT_COORDINATE
				);
				matrices.pop();
			}
		}
	}
}
