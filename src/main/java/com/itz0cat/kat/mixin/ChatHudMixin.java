package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.chat.ChatTimestampsModule;
import com.itz0cat.kat.module.chat.CompactChatModule;
import com.itz0cat.kat.module.chat.LongerChatModule;
import com.itz0cat.kat.module.chat.MentionHighlightModule;
import com.itz0cat.kat.module.chat.SmoothChatModule;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
	@Shadow
	@Final
	private List<ChatHudLine> messages;

	@Shadow
	public abstract void refresh();

	@Shadow
	protected abstract int getLineHeight();

	@Unique
	private long kat$lastMessageAddMs;

	@Unique
	private boolean kat$pushedSmoothMatrix;

	@ModifyConstant(
		method = {"addMessage(Lnet/minecraft/client/gui/hud/ChatHudLine;)V", "addVisibleMessage"},
		constant = @Constant(intValue = 100)
	)
	private int kat$longerChatLimit(int original) {
		KatClient kat = KatClient.getInstance();
		if (kat != null) {
			LongerChatModule mod = kat.getModuleManager().get(LongerChatModule.class);
			if (mod != null && mod.isEnabled()) {
				return mod.getMaxMessages();
			}
		}
		return original;
	}

	@ModifyVariable(
		method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
		at = @At("HEAD"),
		argsOnly = true
	)
	private Text kat$transformChat(Text message) {
		if (message == null) {
			return null;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return message;
		}
		Text current = message;

		CompactChatModule compact = kat.getModuleManager().get(CompactChatModule.class);
		if (compact != null && compact.isEnabled()) {
			String plain = current.getString();
			if (compact.isConsecutiveDuplicate(plain)) {
				if (!messages.isEmpty()) {
					messages.remove(0);
					refresh();
				}
				current = current.copy().append(Text.literal(" (x" + compact.getRepeatCount() + ")").formatted(Formatting.GRAY));
			}
		}

		MentionHighlightModule mention = kat.getModuleManager().get(MentionHighlightModule.class);
		if (mention != null) {
			current = mention.process(current);
		}

		ChatTimestampsModule timestamps = kat.getModuleManager().get(ChatTimestampsModule.class);
		if (timestamps != null) {
			current = timestamps.apply(current);
		}

		return current;
	}

	@Inject(method = "addVisibleMessage", at = @At("HEAD"))
	private void kat$recordSmoothChatTime(ChatHudLine message, CallbackInfo ci) {
		kat$lastMessageAddMs = System.currentTimeMillis();
	}

	@Inject(
		method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V",
		at = @At("HEAD")
	)
	private void kat$beginSmoothChat(DrawContext context, TextRenderer textRenderer, int currentTick, int mouseX,
									 int mouseY, boolean focused, boolean bl, CallbackInfo ci) {
		kat$pushedSmoothMatrix = false;
		KatClient kat = KatClient.getInstance();
		if (kat == null || kat$lastMessageAddMs <= 0L) {
			return;
		}
		SmoothChatModule smooth = kat.getModuleManager().get(SmoothChatModule.class);
		if (smooth == null || !smooth.isEnabled()) {
			return;
		}
		long dur = Math.max(1L, smooth.getDurationMs());
		long elapsed = System.currentTimeMillis() - kat$lastMessageAddMs;
		if (elapsed >= 0L && elapsed < dur) {
			float t = (float) elapsed / (float) dur;
			float eased = 1.0f - (float) Math.pow(1.0f - t, 3.0);
			float offsetY = (1.0f - eased) * Math.max(8, getLineHeight());
			context.getMatrices().pushMatrix();
			context.getMatrices().translate(0.0f, offsetY);
			kat$pushedSmoothMatrix = true;
		}
	}

	@Inject(
		method = "render(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;IIIZZ)V",
		at = @At("RETURN")
	)
	private void kat$endSmoothChat(DrawContext context, TextRenderer textRenderer, int currentTick, int mouseX,
								   int mouseY, boolean focused, boolean bl, CallbackInfo ci) {
		if (kat$pushedSmoothMatrix) {
			context.getMatrices().popMatrix();
			kat$pushedSmoothMatrix = false;
		}
	}
}
