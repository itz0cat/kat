package com.itz0cat.kat.mixin;

import com.itz0cat.kat.KatClient;
import com.itz0cat.kat.module.chat.CompactChatModule;
import com.itz0cat.kat.module.chat.LongerChatModule;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.MessageIndicator;
import net.minecraft.network.message.MessageSignatureData;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
	@Shadow
	@Final
	private List<ChatHudLine> messages;

	@Shadow
	public abstract void refresh();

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
	private Text kat$compactChat(Text message) {
		if (message == null) {
			return null;
		}
		KatClient kat = KatClient.getInstance();
		if (kat == null) {
			return message;
		}
		CompactChatModule mod = kat.getModuleManager().get(CompactChatModule.class);
		if (mod != null && mod.isEnabled()) {
			String plain = message.getString();
			if (mod.isConsecutiveDuplicate(plain)) {
				if (!messages.isEmpty()) {
					messages.remove(0);
					refresh();
				}
				return message.copy().append(Text.literal(" (x" + mod.getRepeatCount() + ")").formatted(Formatting.GRAY));
			}
		}
		return message;
	}
}
