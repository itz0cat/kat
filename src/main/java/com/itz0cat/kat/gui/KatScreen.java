package com.itz0cat.kat.gui;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.core.Category;
import com.itz0cat.kat.core.Module;
import com.itz0cat.kat.core.ModuleManager;
import com.itz0cat.kat.module.utility.ModuleSearchFavoritesModule;
import com.itz0cat.kat.setting.ActionSetting;
import com.itz0cat.kat.setting.BoolSetting;
import com.itz0cat.kat.setting.ColorSetting;
import com.itz0cat.kat.setting.EnumSetting;
import com.itz0cat.kat.setting.KeybindSetting;
import com.itz0cat.kat.setting.NumberSetting;
import com.itz0cat.kat.setting.Setting;
import com.itz0cat.kat.setting.StringListSetting;
import com.itz0cat.kat.setting.StringSetting;
import com.itz0cat.kat.util.ColorUtil;
import com.itz0cat.kat.util.MathUtil;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KatScreen extends Screen {
	private static final int ROW_HEIGHT = 28;
	private static final int ROW_GAP = 4;
	private static final int SETTING_ROW_GAP = 4;
	private static final int TAB_HEIGHT = 22;

	private final Screen parent;
	private final long openedAtMs = System.currentTimeMillis();

	private Category selectedCategory = Category.HUD;
	private boolean favoritesTab = false;
	private boolean allTab = false;

	private Module selectedModule;
	private TextFieldWidget searchField;
	private String searchText = "";

	private double moduleScroll;
	private double settingsScroll;
	private int maxModuleScroll;
	private int maxSettingsScroll;

	// Touch / drag state
	private boolean draggingModules;
	private boolean draggingSettings;
	private double dragStartY;
	private double lastDragY;
	private double dragDistance;

	private NumberSetting activeNumberSlider;
	private int activeSliderX;
	private int activeSliderW;

	private ColorSetting activeColorSlider;
	private int activeColorChannel; // 0=R, 1=G, 2=B
	private int activeColorX;
	private int activeColorW;

	private KeybindSetting listeningKeybind;

	// Inline text fields for StringSetting and StringListSetting
	private final Map<Setting<?>, TextFieldWidget> settingInputs = new HashMap<>();
	private final List<ClickableArea> clickableAreas = new ArrayList<>();
	private ClickableArea pendingTapArea;

	// Cached layout bounds
	private int winX, winY, winW, winH;
	private int sidebarX, sidebarY, sidebarW, sidebarH;
	private int listX, listY, listW, listH;
	private int detailX, detailY, detailW, detailH;
	private boolean compactMode;
	private boolean showingDetailInCompact;

	public KatScreen(Screen parent) {
		super(Text.literal(KatClient.MOD_NAME));
		this.parent = parent;
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			ModuleSearchFavoritesModule sf = kat.getModuleManager().get(ModuleSearchFavoritesModule.class);
			if (sf != null && sf.shouldOpenFavoritesFirst() && !kat.getModuleManager().getFavorites().isEmpty()) {
				this.favoritesTab = true;
			}
		}
	}

	@Override
	protected void init() {
		super.init();
		clearChildren();
		settingInputs.clear();

		computeLayout();

		int searchW = Math.min(180, Math.max(90, winW - 230));
		searchField = new TextFieldWidget(
			textRenderer,
			winX + 68,
			winY + 7,
			searchW,
			20,
			Text.literal("Search")
		);
		searchField.setMaxLength(64);
		searchField.setPlaceholder(Text.literal("Search modules..."));
		searchField.setText(searchText);
		searchField.setChangedListener(text -> {
			searchText = text;
			moduleScroll = 0;
		});
		addDrawableChild(searchField);

		int hudBtnX = winX + winW - 118;
		addDrawableChild(ButtonWidget.builder(Text.literal("HUD"), btn -> {
			if (client != null) {
				client.setScreen(new HudEditorScreen(this));
			}
		}).dimensions(hudBtnX, winY + 7, 54, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Close"), btn -> close())
			.dimensions(winX + winW - 60, winY + 7, 52, 20).build());

		if (selectedModule == null) {
			List<Module> initial = getFilteredModules();
			if (!initial.isEmpty()) {
				selectedModule = initial.get(0);
			}
		}
		rebuildSettingInputs();
	}

	private void computeLayout() {
		winW = Math.min(640, Math.max(280, width - 24));
		winH = Math.min(400, Math.max(210, height - 24));
		winX = (width - winW) / 2;
		winY = (height - winH) / 2;

		int headerH = 34;
		compactMode = winW < 450;

		sidebarW = compactMode ? 88 : 108;
		sidebarX = winX + 8;
		sidebarY = winY + headerH + 4;
		sidebarH = winH - headerH - 12;

		int contentX = sidebarX + sidebarW + 8;
		int contentW = winX + winW - 8 - contentX;

		if (compactMode) {
			listX = contentX;
			listY = sidebarY;
			listW = contentW;
			listH = sidebarH;

			detailX = contentX;
			detailY = sidebarY;
			detailW = contentW;
			detailH = sidebarH;
		} else {
			listW = (int) (contentW * 0.50);
			listX = contentX;
			listY = sidebarY;
			listH = sidebarH;

			detailX = listX + listW + 8;
			detailY = sidebarY;
			detailW = winX + winW - 8 - detailX;
			detailH = sidebarH;
		}
	}

	private void rebuildSettingInputs() {
		for (TextFieldWidget field : settingInputs.values()) {
			remove(field);
		}
		settingInputs.clear();
		if (selectedModule == null) {
			return;
		}
		for (Setting<?> setting : selectedModule.getSettings()) {
			if (setting instanceof StringSetting strSetting) {
				TextFieldWidget tf = new TextFieldWidget(textRenderer, 0, 0, 120, 20, Text.literal(setting.getName()));
				tf.setMaxLength(strSetting.getMaxLength());
				tf.setText(strSetting.get());
				tf.setChangedListener(strSetting::set);
				addDrawableChild(tf);
				settingInputs.put(setting, tf);
			} else if (setting instanceof StringListSetting) {
				TextFieldWidget tf = new TextFieldWidget(textRenderer, 0, 0, 100, 20, Text.literal("New item"));
				tf.setMaxLength(128);
				tf.setPlaceholder(Text.literal("Add entry..."));
				addDrawableChild(tf);
				settingInputs.put(setting, tf);
			}
		}
	}

	private List<Module> getFilteredModules() {
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return List.of();
		}
		ModuleManager mm = kat.getModuleManager();
		boolean searching = searchText != null && !searchText.isBlank();
		Category catFilter = (searching || allTab || favoritesTab) ? null : selectedCategory;
		return mm.search(searchText, catFilter, favoritesTab && !searching);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		computeLayout();
		clickableAreas.clear();

		float anim = MathUtil.clamp((System.currentTimeMillis() - openedAtMs) / 140.0f, 0.0f, 1.0f);
		int slideOffset = Math.round((1.0f - anim) * 8.0f);

		context.fill(0, 0, width, height, ColorUtil.multiplyAlpha(KatTheme.BG_BACKDROP, anim));

		int wy = winY + slideOffset;
		KatTheme.drawRoundedPanel(context, winX, wy, winW, winH, KatTheme.BG_WINDOW, KatTheme.BORDER_SUBTLE);
		// Header separator & title
		context.fill(winX + 1, wy + 33, winX + winW - 1, wy + 34, KatTheme.BORDER_SUBTLE);
		context.drawTextWithShadow(textRenderer, KatClient.MOD_NAME, winX + 12, wy + 12, KatTheme.accent());

		int enabledCount = 0;
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			for (Module m : kat.getModuleManager().getModules()) {
				if (m.isEnabled()) {
					enabledCount++;
				}
			}
		}
		if (winW > 420) {
			String countLabel = enabledCount + " on";
			context.drawText(textRenderer, countLabel, winX + 38, wy + 13, KatTheme.TEXT_MUTED, false);
		}

		renderSidebar(context, mouseX, mouseY);
		if (!compactMode || !showingDetailInCompact) {
			renderModuleList(context, mouseX, mouseY);
		}
		if (!compactMode || showingDetailInCompact) {
			renderSettingsPanel(context, mouseX, mouseY);
		}

		super.render(context, mouseX, mouseY, delta);
	}

	private void renderSidebar(DrawContext ctx, int mouseX, int mouseY) {
		KatTheme.drawRoundedPanel(ctx, sidebarX, sidebarY, sidebarW, sidebarH, KatTheme.BG_SIDEBAR, KatTheme.BORDER_SUBTLE);
		int y = sidebarY + 6;
		int tabW = sidebarW - 8;
		int tabX = sidebarX + 4;

		y = drawSidebarTab(ctx, tabX, y, tabW, "Favorites", favoritesTab && !allTab, mouseX, mouseY, () -> {
			favoritesTab = true;
			allTab = false;
			showingDetailInCompact = false;
			moduleScroll = 0;
		});
		y = drawSidebarTab(ctx, tabX, y, tabW, "All", allTab, mouseX, mouseY, () -> {
			allTab = true;
			favoritesTab = false;
			showingDetailInCompact = false;
			moduleScroll = 0;
		});
		for (Category cat : Category.values()) {
			boolean active = !favoritesTab && !allTab && selectedCategory == cat;
			y = drawSidebarTab(ctx, tabX, y, tabW, cat.getDisplayName(), active, mouseX, mouseY, () -> {
				selectedCategory = cat;
				favoritesTab = false;
				allTab = false;
				showingDetailInCompact = false;
				moduleScroll = 0;
			});
		}
	}

	private int drawSidebarTab(DrawContext ctx, int x, int y, int w, String label, boolean active,
							   int mouseX, int mouseY, Runnable onClick) {
		boolean hovered = isInside(mouseX, mouseY, x, y, w, TAB_HEIGHT);
		int bg = active ? KatTheme.accentSoft() : (hovered ? KatTheme.BG_CARD_HOVER : 0x00000000);
		int border = active ? KatTheme.accent() : 0x00000000;
		if (bg != 0) {
			KatTheme.drawRoundedPanel(ctx, x, y, w, TAB_HEIGHT, bg, border);
		}
		if (active) {
			ctx.fill(x + 1, y + 4, x + 3, y + TAB_HEIGHT - 4, KatTheme.accent());
		}
		int textCol = active ? KatTheme.TEXT_PRIMARY : KatTheme.TEXT_MUTED;
		String clipped = textRenderer.trimToWidth(label, w - 12);
		ctx.drawText(textRenderer, clipped, x + 7, y + (TAB_HEIGHT - textRenderer.fontHeight) / 2, textCol, false);
		clickableAreas.add(new ClickableArea(x, y, w, TAB_HEIGHT, onClick));
		return y + TAB_HEIGHT + 3;
	}

	private void renderModuleList(DrawContext ctx, int mouseX, int mouseY) {
		KatTheme.drawRoundedPanel(ctx, listX, listY, listW, listH, KatTheme.BG_SIDEBAR, KatTheme.BORDER_SUBTLE);
		List<Module> modules = getFilteredModules();

		int totalH = modules.size() * (ROW_HEIGHT + ROW_GAP) + 8;
		maxModuleScroll = Math.max(0, totalH - listH);
		moduleScroll = MathUtil.clamp(moduleScroll, 0, maxModuleScroll);

		ctx.enableScissor(listX + 1, listY + 1, listX + listW - 1, listY + listH - 1);
		if (modules.isEmpty()) {
			ctx.drawCenteredTextWithShadow(textRenderer, "No modules match", listX + listW / 2, listY + 24, KatTheme.TEXT_MUTED);
		} else {
			int y = listY + 6 - (int) Math.round(moduleScroll);
			int rowX = listX + 6;
			int rowW = listW - 12;
			for (Module m : modules) {
				if (y + ROW_HEIGHT >= listY && y <= listY + listH) {
					drawModuleRow(ctx, m, rowX, y, rowW, mouseX, mouseY);
				}
				y += ROW_HEIGHT + ROW_GAP;
			}
		}
		ctx.disableScissor();
	}

	private void drawModuleRow(DrawContext ctx, Module m, int x, int y, int w, int mouseX, int mouseY) {
		boolean selected = m == selectedModule;
		boolean hovered = isInside(mouseX, mouseY, x, y, w, ROW_HEIGHT);
		int bg = m.isEnabled()
			? ColorUtil.withAlpha(KatTheme.accent(), hovered ? 95 : 70)
			: (hovered ? KatTheme.BG_CARD_HOVER : KatTheme.BG_CARD);
		int border = selected ? KatTheme.accent() : KatTheme.BORDER_SUBTLE;
		KatTheme.drawRoundedPanel(ctx, x, y, w, ROW_HEIGHT, bg, border);

		if (m.isEnabled()) {
			ctx.fill(x + 1, y + 4, x + 4, y + ROW_HEIGHT - 4, KatTheme.accent());
		}

		int btnSize = 22;
		int gearX = x + w - btnSize - 3;
		int starX = gearX - btnSize - 3;
		int btnY = y + (ROW_HEIGHT - btnSize) / 2;

		// Name + status text
		int textMaxW = Math.max(30, starX - (x + 10));
		String nameStr = textRenderer.trimToWidth(m.getName(), textMaxW);
		KatClient kat = KatClient.getInstance();
		ModuleSearchFavoritesModule sf = kat != null ? kat.getModuleManager().get(ModuleSearchFavoritesModule.class) : null;
		boolean showDesc = sf == null || sf.shouldShowDescriptions();
		if (showDesc) {
			ctx.drawTextWithShadow(textRenderer, nameStr, x + 9, y + 5, m.isEnabled() ? KatTheme.TEXT_PRIMARY : 0xFFD1D5DB);
			String descStr = textRenderer.trimToWidth(m.getDescription(), textMaxW);
			ctx.drawText(textRenderer, descStr, x + 9, y + 16, KatTheme.TEXT_MUTED, false);
		} else {
			ctx.drawTextWithShadow(textRenderer, nameStr, x + 9, y + 10, m.isEnabled() ? KatTheme.TEXT_PRIMARY : 0xFFD1D5DB);
		}

		// Main row tap -> toggle
		clickableAreas.add(new ClickableArea(x, y, starX - x - 2, ROW_HEIGHT, m::toggle));

		// Star button -> favorite
		boolean starHover = isInside(mouseX, mouseY, starX, btnY, btnSize, btnSize);
		KatTheme.drawRoundedPanel(ctx, starX, btnY, btnSize, btnSize,
			starHover ? KatTheme.BG_CARD_HOVER : KatTheme.BG_INPUT, KatTheme.BORDER_SUBTLE);
		String starIcon = m.isFavorite() ? "*" : "+";
		int starColor = m.isFavorite() ? KatTheme.WARNING : KatTheme.TEXT_MUTED;
		ctx.drawCenteredTextWithShadow(textRenderer, starIcon, starX + btnSize / 2, btnY + 7, starColor);
		clickableAreas.add(new ClickableArea(starX, btnY, btnSize, btnSize, m::toggleFavorite));

		// Gear/Settings button -> select module
		boolean gearHover = isInside(mouseX, mouseY, gearX, btnY, btnSize, btnSize);
		KatTheme.drawRoundedPanel(ctx, gearX, btnY, btnSize, btnSize,
			gearHover ? KatTheme.BG_CARD_HOVER : KatTheme.BG_INPUT, selected ? KatTheme.accent() : KatTheme.BORDER_SUBTLE);
		ctx.drawCenteredTextWithShadow(textRenderer, "...", gearX + btnSize / 2, btnY + 7, KatTheme.TEXT_PRIMARY);
		clickableAreas.add(new ClickableArea(gearX, btnY, btnSize, btnSize, () -> {
			selectedModule = m;
			settingsScroll = 0;
			showingDetailInCompact = true;
			rebuildSettingInputs();
		}));
	}

	private void renderSettingsPanel(DrawContext ctx, int mouseX, int mouseY) {
		KatTheme.drawRoundedPanel(ctx, detailX, detailY, detailW, detailH, KatTheme.BG_SIDEBAR, KatTheme.BORDER_SUBTLE);
		if (selectedModule == null) {
			ctx.drawCenteredTextWithShadow(textRenderer, "Tap '...' on a module", detailX + detailW / 2, detailY + 30, KatTheme.TEXT_MUTED);
			return;
		}

		int headerY = detailY + 6;
		int x = detailX + 8;
		int w = detailW - 16;

		if (compactMode) {
			KatTheme.drawRoundedPanel(ctx, x, headerY, 44, 20, KatTheme.BG_CARD, KatTheme.BORDER_SUBTLE);
			ctx.drawCenteredTextWithShadow(textRenderer, "< Back", x + 22, headerY + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(x, headerY, 44, 20, () -> showingDetailInCompact = false));
			ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(selectedModule.getName(), w - 104),
				x + 50, headerY + 6, KatTheme.TEXT_PRIMARY);
		} else {
			ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(selectedModule.getName(), w - 58),
				x, headerY + 5, KatTheme.TEXT_PRIMARY);
		}

		int toggleW = 50;
		int toggleX = detailX + detailW - 8 - toggleW;
		int toggleColor = selectedModule.isEnabled() ? KatTheme.SUCCESS : KatTheme.DANGER;
		KatTheme.drawRoundedPanel(ctx, toggleX, headerY, toggleW, 20, ColorUtil.withAlpha(toggleColor, 80), toggleColor);
		ctx.drawCenteredTextWithShadow(textRenderer, selectedModule.isEnabled() ? "ON" : "OFF",
			toggleX + toggleW / 2, headerY + 6, KatTheme.TEXT_PRIMARY);
		clickableAreas.add(new ClickableArea(toggleX, headerY, toggleW, 20, selectedModule::toggle));

		String desc = textRenderer.trimToWidth(selectedModule.getDescription(), w);
		ctx.drawText(textRenderer, desc, x, headerY + 24, KatTheme.TEXT_MUTED, false);
		ctx.fill(detailX + 1, headerY + 36, detailX + detailW - 1, headerY + 37, KatTheme.BORDER_SUBTLE);

		int bodyTop = headerY + 41;
		int bodyH = detailY + detailH - bodyTop - 4;
		List<Setting<?>> visible = new ArrayList<>();
		for (Setting<?> s : selectedModule.getSettings()) {
			if (s.isVisible()) {
				visible.add(s);
			}
		}

		// Hide all inline text fields by default; re-enable only those currently visible inside scissor
		for (TextFieldWidget tf : settingInputs.values()) {
			tf.setVisible(false);
		}

		ctx.enableScissor(detailX + 1, bodyTop, detailX + detailW - 1, detailY + detailH - 1);
		int y = bodyTop - (int) Math.round(settingsScroll);
		int totalH = 0;
		for (Setting<?> s : visible) {
			int h = measureSettingHeight(s);
			if (y + h >= bodyTop && y <= detailY + detailH) {
				drawSettingWidget(ctx, s, x, y, w, h, mouseX, mouseY, bodyTop, detailY + detailH);
			}
			y += h + SETTING_ROW_GAP;
			totalH += h + SETTING_ROW_GAP;
		}
		maxSettingsScroll = Math.max(0, totalH + 6 - bodyH);
		settingsScroll = MathUtil.clamp(settingsScroll, 0, maxSettingsScroll);
		ctx.disableScissor();
	}

	private int measureSettingHeight(Setting<?> setting) {
		if (setting instanceof ColorSetting) {
			return 78;
		}
		if (setting instanceof NumberSetting) {
			return 42;
		}
		if (setting instanceof StringSetting) {
			return 42;
		}
		if (setting instanceof StringListSetting listSetting) {
			int entries = Math.min(6, listSetting.get().size());
			return 44 + entries * 22;
		}
		return 24;
	}

	private void drawSettingWidget(DrawContext ctx, Setting<?> s, int x, int y, int w, int h,
								   int mouseX, int mouseY, int clipTop, int clipBottom) {
		KatTheme.drawRoundedPanel(ctx, x, y, w, h, KatTheme.BG_CARD, KatTheme.BORDER_SUBTLE);

		if (s instanceof ActionSetting act) {
			KatTheme.drawRoundedPanel(ctx, x, y, w, h, KatTheme.accentSoft(), KatTheme.accent());
			ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(act.getName(), w - 12), x + w / 2, y + 8, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(x, y, w, h, act::trigger));
		} else if (s instanceof BoolSetting b) {
			ctx.drawText(textRenderer, textRenderer.trimToWidth(b.getName(), w - 54), x + 6, y + 8, KatTheme.TEXT_PRIMARY, false);
			int bw = 42;
			int bx = x + w - bw - 4;
			int by = y + 2;
			int col = b.isEnabled() ? KatTheme.SUCCESS : KatTheme.TEXT_MUTED;
			KatTheme.drawRoundedPanel(ctx, bx, by, bw, 20, ColorUtil.withAlpha(col, 65), col);
			ctx.drawCenteredTextWithShadow(textRenderer, b.isEnabled() ? "ON" : "OFF", bx + bw / 2, by + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(bx, by, bw, 20, b::toggle));
		} else if (s instanceof EnumSetting<?> e) {
			String val = e.get().name();
			ctx.drawText(textRenderer, textRenderer.trimToWidth(e.getName(), w - 82), x + 6, y + 8, KatTheme.TEXT_PRIMARY, false);
			int bw = Math.min(96, Math.max(58, w / 2));
			int bx = x + w - bw - 4;
			int by = y + 2;
			KatTheme.drawRoundedPanel(ctx, bx, by, bw, 20, KatTheme.BG_INPUT, KatTheme.accent());
			ctx.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(val, bw - 8), bx + bw / 2, by + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(bx, by, bw, 20, e::cycle));
		} else if (s instanceof KeybindSetting kb) {
			ctx.drawText(textRenderer, textRenderer.trimToWidth(kb.getName(), w - 108), x + 6, y + 8, KatTheme.TEXT_PRIMARY, false);
			int clrW = 24;
			int clrX = x + w - clrW - 4;
			int bindW = 64;
			int bindX = clrX - bindW - 3;
			int by = y + 2;
			boolean listening = listeningKeybind == kb;
			KatTheme.drawRoundedPanel(ctx, bindX, by, bindW, 20,
				listening ? KatTheme.accentSoft() : KatTheme.BG_INPUT, listening ? KatTheme.accent() : KatTheme.BORDER_SUBTLE);
			ctx.drawCenteredTextWithShadow(textRenderer, listening ? "Key..." : kb.getKeyName(),
				bindX + bindW / 2, by + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(bindX, by, bindW, 20, () -> listeningKeybind = kb));

			KatTheme.drawRoundedPanel(ctx, clrX, by, clrW, 20, KatTheme.BG_INPUT, KatTheme.BORDER_SUBTLE);
			ctx.drawCenteredTextWithShadow(textRenderer, "X", clrX + clrW / 2, by + 6, KatTheme.TEXT_MUTED);
			clickableAreas.add(new ClickableArea(clrX, by, clrW, 20, () -> {
				if (listeningKeybind == kb) {
					listeningKeybind = null;
				}
				kb.clear();
			}));
		} else if (s instanceof NumberSetting n) {
			ctx.drawText(textRenderer, n.getName(), x + 6, y + 5, KatTheme.TEXT_PRIMARY, false);
			String valText = n.formatValue();
			ctx.drawText(textRenderer, valText, x + w - 6 - textRenderer.getWidth(valText), y + 5, KatTheme.accent(), false);

			int btnW = 20;
			int minusX = x + 6;
			int plusX = x + w - btnW - 6;
			int barY = y + 18;
			KatTheme.drawRoundedPanel(ctx, minusX, barY, btnW, 20, KatTheme.BG_INPUT, KatTheme.BORDER_SUBTLE);
			ctx.drawCenteredTextWithShadow(textRenderer, "-", minusX + btnW / 2, barY + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(minusX, barY, btnW, 20, () -> n.set(n.get() - n.getStep())));

			KatTheme.drawRoundedPanel(ctx, plusX, barY, btnW, 20, KatTheme.BG_INPUT, KatTheme.BORDER_SUBTLE);
			ctx.drawCenteredTextWithShadow(textRenderer, "+", plusX + btnW / 2, barY + 6, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(plusX, barY, btnW, 20, () -> n.set(n.get() + n.getStep())));

			int sliderX = minusX + btnW + 4;
			int sliderW = Math.max(20, plusX - 4 - sliderX);
			int trackY = barY + 6;
			ctx.fill(sliderX, trackY, sliderX + sliderW, trackY + 8, KatTheme.BG_INPUT);
			int fillW = Math.round((float) (sliderW * n.getProgress()));
			ctx.fill(sliderX, trackY, sliderX + fillW, trackY + 8, KatTheme.accent());
			KatTheme.drawBorder(ctx, sliderX, trackY, sliderW, 8, KatTheme.BORDER_SUBTLE);

			clickableAreas.add(new ClickableArea(sliderX, barY, sliderW, 20, true, () -> {
				activeNumberSlider = n;
				activeSliderX = sliderX;
				activeSliderW = sliderW;
				n.setFromProgress((double) (mouseX - sliderX) / sliderW);
			}));
		} else if (s instanceof ColorSetting c) {
			ctx.drawText(textRenderer, c.getName() + " " + c.toHex(), x + 6, y + 5, KatTheme.TEXT_PRIMARY, false);
			ctx.fill(x + w - 28, y + 4, x + w - 6, y + 14, c.getArgb());
			KatTheme.drawBorder(ctx, x + w - 28, y + 4, 22, 10, KatTheme.BORDER_SUBTLE);

			drawColorBar(ctx, c, 0, "R", c.getRed(), 0xFFEF4444, x + 6, y + 18, w - 12, mouseX);
			drawColorBar(ctx, c, 1, "G", c.getGreen(), 0xFF22C55E, x + 6, y + 38, w - 12, mouseX);
			drawColorBar(ctx, c, 2, "B", c.getBlue(), 0xFF3B82F6, x + 6, y + 58, w - 12, mouseX);
		} else if (s instanceof StringSetting) {
			ctx.drawText(textRenderer, s.getName(), x + 6, y + 5, KatTheme.TEXT_PRIMARY, false);
			TextFieldWidget tf = settingInputs.get(s);
			if (tf != null) {
				tf.setX(x + 6);
				tf.setY(y + 18);
				tf.setWidth(w - 12);
				tf.setVisible(y + 18 >= clipTop && y + 38 <= clipBottom);
			}
		} else if (s instanceof StringListSetting listSetting) {
			ctx.drawText(textRenderer, s.getName() + " (" + listSetting.get().size() + ")", x + 6, y + 5, KatTheme.TEXT_PRIMARY, false);
			TextFieldWidget tf = settingInputs.get(s);
			int addW = 36;
			if (tf != null) {
				tf.setX(x + 6);
				tf.setY(y + 18);
				tf.setWidth(Math.max(40, w - addW - 16));
				tf.setVisible(y + 18 >= clipTop && y + 38 <= clipBottom);
			}
			int addX = x + w - addW - 6;
			KatTheme.drawRoundedPanel(ctx, addX, y + 18, addW, 20, KatTheme.accentSoft(), KatTheme.accent());
			ctx.drawCenteredTextWithShadow(textRenderer, "Add", addX + addW / 2, y + 24, KatTheme.TEXT_PRIMARY);
			clickableAreas.add(new ClickableArea(addX, y + 18, addW, 20, () -> {
				if (tf != null && !tf.getText().isBlank()) {
					listSetting.addEntry(tf.getText());
					tf.setText("");
				}
			}));

			List<String> items = listSetting.get();
			int maxShow = Math.min(6, items.size());
			for (int i = 0; i < maxShow; i++) {
				int iy = y + 42 + i * 22;
				String item = items.get(i);
				ctx.fill(x + 6, iy, x + w - 28, iy + 18, KatTheme.BG_INPUT);
				ctx.drawText(textRenderer, textRenderer.trimToWidth(item, w - 42), x + 10, iy + 5, KatTheme.TEXT_PRIMARY, false);
				int delX = x + w - 26;
				final int idx = i;
				KatTheme.drawRoundedPanel(ctx, delX, iy, 20, 18, KatTheme.BG_INPUT, KatTheme.DANGER);
				ctx.drawCenteredTextWithShadow(textRenderer, "X", delX + 10, iy + 5, KatTheme.DANGER);
				clickableAreas.add(new ClickableArea(delX, iy, 20, 18, () -> listSetting.removeEntry(idx)));
			}
		}
	}

	private void drawColorBar(DrawContext ctx, ColorSetting c, int channel, String label, int val,
							  int barColor, int x, int y, int w, int mouseX) {
		ctx.drawText(textRenderer, label, x, y + 4, KatTheme.TEXT_MUTED, false);
		int trackX = x + 14;
		int trackW = Math.max(20, w - 42);
		ctx.fill(trackX, y + 3, trackX + trackW, y + 13, KatTheme.BG_INPUT);
		int fillW = Math.round(trackW * (val / 255.0f));
		ctx.fill(trackX, y + 3, trackX + fillW, y + 13, barColor);
		KatTheme.drawBorder(ctx, trackX, y + 3, trackW, 10, KatTheme.BORDER_SUBTLE);

		String numStr = Integer.toString(val);
		ctx.drawText(textRenderer, numStr, x + w - textRenderer.getWidth(numStr), y + 4, KatTheme.TEXT_PRIMARY, false);

		clickableAreas.add(new ClickableArea(trackX, y, trackW, 18, true, () -> {
			activeColorSlider = c;
			activeColorChannel = channel;
			activeColorX = trackX;
			activeColorW = trackW;
			applyColorChannel(c, channel, (double) (mouseX - trackX) / trackW);
		}));
	}

	private void applyColorChannel(ColorSetting c, int channel, double ratio) {
		int v = MathUtil.clamp((int) Math.round(ratio * 255.0), 0, 255);
		int r = c.getRed();
		int g = c.getGreen();
		int b = c.getBlue();
		if (channel == 0) {
			r = v;
		} else if (channel == 1) {
			g = v;
		} else {
			b = v;
		}
		c.setRgb(r, g, b);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		double mx = click.x();
		double my = click.y();

		pendingTapArea = null;
		for (ClickableArea area : clickableAreas) {
			if (isInside(mx, my, area.x, area.y, area.w, area.h)) {
				if (area.immediate) {
					area.action.run();
					return true;
				}
				pendingTapArea = area;
			}
		}

		dragStartY = my;
		lastDragY = my;
		dragDistance = 0;
		draggingModules = (!compactMode || !showingDetailInCompact) && isInside(mx, my, listX, listY, listW, listH);
		draggingSettings = (!compactMode || showingDetailInCompact) && isInside(mx, my, detailX, detailY, detailW, detailH);
		return true;
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (activeNumberSlider != null && activeSliderW > 0) {
			activeNumberSlider.setFromProgress((click.x() - activeSliderX) / activeSliderW);
			return true;
		}
		if (activeColorSlider != null && activeColorW > 0) {
			applyColorChannel(activeColorSlider, activeColorChannel, (click.x() - activeColorX) / activeColorW);
			return true;
		}
		double dy = click.y() - lastDragY;
		lastDragY = click.y();
		dragDistance += Math.abs(dy);
		if (dragDistance >= 5.0) {
			pendingTapArea = null;
		}
		if (draggingModules) {
			moduleScroll = MathUtil.clamp(moduleScroll - dy, 0, maxModuleScroll);
			return true;
		}
		if (draggingSettings) {
			settingsScroll = MathUtil.clamp(settingsScroll - dy, 0, maxSettingsScroll);
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		if (pendingTapArea != null && dragDistance < 5.0
			&& isInside(click.x(), click.y(), pendingTapArea.x, pendingTapArea.y, pendingTapArea.w, pendingTapArea.h)) {
			pendingTapArea.action.run();
		}
		pendingTapArea = null;
		activeNumberSlider = null;
		activeColorSlider = null;
		draggingModules = false;
		draggingSettings = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		double delta = -verticalAmount * 18.0;
		if ((!compactMode || !showingDetailInCompact) && isInside(mouseX, mouseY, listX, listY, listW, listH)) {
			moduleScroll = MathUtil.clamp(moduleScroll + delta, 0, maxModuleScroll);
			return true;
		}
		if ((!compactMode || showingDetailInCompact) && isInside(mouseX, mouseY, detailX, detailY, detailW, detailH)) {
			settingsScroll = MathUtil.clamp(settingsScroll + delta, 0, maxSettingsScroll);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (listeningKeybind != null) {
			int code = input.key();
			if (code == GLFW.GLFW_KEY_ESCAPE || code == GLFW.GLFW_KEY_BACKSPACE || code == GLFW.GLFW_KEY_DELETE) {
				listeningKeybind.clear();
			} else {
				listeningKeybind.set(code);
			}
			listeningKeybind = null;
			return true;
		}
		if (input.key() == GLFW.GLFW_KEY_ESCAPE) {
			close();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public boolean charTyped(CharInput input) {
		return super.charTyped(input);
	}

	@Override
	public void close() {
		KatClient kat = KatClient.getInstance();
		if (kat != null && kat.getConfigManager() != null) {
			kat.getConfigManager().save();
		}
		if (client != null) {
			client.setScreen(parent);
		}
	}

	private static boolean isInside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private record ClickableArea(int x, int y, int w, int h, boolean immediate, Runnable action) {
		ClickableArea(int x, int y, int w, int h, Runnable action) {
			this(x, y, w, h, false, action);
		}
	}
}
