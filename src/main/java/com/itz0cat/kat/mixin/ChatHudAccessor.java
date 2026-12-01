package com.itz0cat.kat.mixin;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(ChatHud.class)
public interface ChatHudAccessor {
	@Accessor("scrolledLines")
	int kat$getScrolledLines();

	@Accessor("visibleMessages")
	List<ChatHudLine.Visible> kat$getVisibleMessages();

	@Invoker("getLineHeight")
	int kat$getLineHeight();

	@Invoker("getChatScale")
	double kat$getChatScale();

	@Invoker("getWidth")
	int kat$getWidth();

	default String kat$extractLineText(List<ChatHudLine.Visible> visible, int lineIdx) {
		if (visible == null || lineIdx < 0 || lineIdx >= visible.size()) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		visible.get(lineIdx).content().accept((index, style, codePoint) -> {
			sb.appendCodePoint(codePoint);
			return true;
		});
		return sb.toString().trim();
	}
}
