package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CoordinatesModule extends HudModule {
	private final BoolSetting showChunks = bool("Chunk Coords", "Show current chunk X/Z", true);
	private final BoolSetting showNetherConvert = bool("Dimension Convert", "Show Overworld/Nether equivalent coords", true);

	public CoordinatesModule() {
		super("Coordinates", "Shows X/Y/Z, optional chunk coords and Nether/Overworld conversion", 6, 6);
		setEnabled(true, false);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		double x = 123.4;
		double y = 64.0;
		double z = -45.6;
		boolean inNether = false;
		boolean inOverworld = true;

		if (isPlayerReady()) {
			x = mc.player.getX();
			y = mc.player.getY();
			z = mc.player.getZ();
			inNether = mc.world.getRegistryKey() == World.NETHER;
			inOverworld = mc.world.getRegistryKey() == World.OVERWORLD;
		} else if (!preview) {
			return;
		}

		List<String> lines = new ArrayList<>();
		lines.add(String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", x, y, z));
		if (showChunks.isEnabled()) {
			BlockPos bp = BlockPos.ofFloored(x, y, z);
			lines.add(String.format(Locale.ROOT, "Chunk: %d, %d [%d, %d]",
				bp.getX() >> 4, bp.getZ() >> 4, bp.getX() & 15, bp.getZ() & 15));
		}
		if (showNetherConvert.isEnabled() && (inNether || inOverworld)) {
			if (inNether) {
				lines.add(String.format(Locale.ROOT, "Overworld: %.0f / %.0f", x * 8.0, z * 8.0));
			} else {
				lines.add(String.format(Locale.ROOT, "Nether: %.0f / %.0f", x / 8.0, z / 8.0));
			}
		}
		drawTextBox(context, lines);
	}
}
