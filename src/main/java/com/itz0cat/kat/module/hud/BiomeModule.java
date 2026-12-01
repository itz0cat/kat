package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.biome.Biome;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class BiomeModule extends HudModule {
	public BiomeModule() {
		super("Biome", "Displays the current biome name", 110, 76);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		String biomeName = null;
		if (isPlayerReady()) {
			Optional<RegistryKey<Biome>> key = mc.world.getBiome(mc.player.getBlockPos()).getKey();
			if (key.isPresent()) {
				biomeName = formatBiomePath(key.get().getValue().getPath());
			}
		} else if (preview) {
			biomeName = "Plains";
		}
		if (biomeName == null) {
			return;
		}
		drawTextBox(context, List.of("Biome: " + biomeName));
	}

	public static String formatBiomePath(String path) {
		if (path == null || path.isEmpty()) {
			return "Unknown";
		}
		String[] parts = path.split("_");
		StringBuilder sb = new StringBuilder();
		for (String p : parts) {
			if (p.isEmpty()) {
				continue;
			}
			if (!sb.isEmpty()) {
				sb.append(' ');
			}
			sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1).toLowerCase(Locale.ROOT));
		}
		return sb.toString();
	}
}
