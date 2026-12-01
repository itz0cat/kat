package com.itz0cat.kat.module.hud;

import com.itz0cat.kat.core.HudModule;
import com.itz0cat.kat.setting.BoolSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MemoryCpuModule extends HudModule {
	private final BoolSetting showCpu = bool("Show CPU", "Display JVM CPU load when supported by platform", true);

	private boolean cpuChecked;
	private Method cpuLoadMethod;
	private OperatingSystemMXBean osBean;

	public MemoryCpuModule() {
		super("Memory/CPU", "Displays JVM RAM usage and optional CPU usage", 110, 140);
	}

	@Override
	protected void drawHudContent(DrawContext context, RenderTickCounter tickCounter, boolean preview) {
		Runtime rt = Runtime.getRuntime();
		long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
		long maxMb = rt.maxMemory() / (1024L * 1024L);
		int pct = maxMb > 0 ? (int) Math.round(usedMb * 100.0 / maxMb) : 0;

		List<String> lines = new ArrayList<>();
		lines.add(String.format(Locale.ROOT, "Mem: %d%% (%d/%dMB)", pct, usedMb, maxMb));

		if (showCpu.isEnabled()) {
			double cpu = readCpuPercent();
			if (cpu >= 0.0) {
				lines.add(String.format(Locale.ROOT, "CPU: %.0f%%", cpu));
			}
		}
		drawTextBox(context, lines);
	}

	private double readCpuPercent() {
		if (!cpuChecked) {
			cpuChecked = true;
			try {
				osBean = ManagementFactory.getOperatingSystemMXBean();
				if (osBean != null) {
					for (String mName : new String[]{"getProcessCpuLoad", "getCpuLoad", "getSystemCpuLoad"}) {
						try {
							Method m = osBean.getClass().getMethod(mName);
							m.setAccessible(true);
							cpuLoadMethod = m;
							break;
						} catch (Throwable ignored) {
						}
					}
				}
			} catch (Throwable ignored) {
				osBean = null;
				cpuLoadMethod = null;
			}
		}
		if (osBean == null || cpuLoadMethod == null) {
			return -1.0;
		}
		try {
			Object res = cpuLoadMethod.invoke(osBean);
			if (res instanceof Number num) {
				double val = num.doubleValue();
				if (val >= 0.0 && val <= 1.0) {
					return val * 100.0;
				}
			}
		} catch (Throwable ignored) {
			cpuLoadMethod = null;
		}
		return -1.0;
	}
}
