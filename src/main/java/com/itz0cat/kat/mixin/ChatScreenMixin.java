package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.chat.MessageCopyModule;
import com.itz0cat.kat.util.ChatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void kat$copyChatLineOnClick(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
		if (click.button() != 0) {
			return;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return;
		}
		MessageCopyModule copyMod = kat.getModuleManager().get(MessageCopyModule.class);
		if (copyMod == null || !copyMod.isEnabled()) {
			return;
		}
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc == null || mc.inGameHud == null || mc.inGameHud.getChatHud() == null) {
			return;
		}
		ChatHud hud = mc.inGameHud.getChatHud();
		ChatHudAccessor acc = (ChatHudAccessor) hud;
		double scale = acc.kat$getChatScale();
		if (scale <= 0) {
			return;
		}
		int screenH = mc.getWindow().getScaledHeight();
		double chatX = click.x() / scale - 4.0;
		double chatY = ((screenH - 40.0) - click.y()) / scale;
		int width = MathHelper.ceil(acc.kat$getWidth() / scale);
		if (chatX < -4 || chatX > width + 4 || chatY < 0) {
			return;
		}
		int lineHeight = acc.kat$getLineHeight();
		if (lineHeight <= 0) {
			return;
		}
		int lineIdx = (int) (chatY / lineHeight) + acc.kat$getScrolledLines();
		List<ChatHudLine.Visible> visible = acc.kat$getVisibleMessages();
		if (lineIdx < 0 || lineIdx >= visible.size()) {
			return;
		}
		// Find full message bounds around lineIdx (endOfEntry marks the oldest visual line of a wrapped entry, or newest depending on order)
		String lineText = ChatUtil.extractLineText(visible, lineIdx);
		if (lineText != null && !lineText.isBlank()) {
			copyMod.copyText(lineText);
		}
	}
}
