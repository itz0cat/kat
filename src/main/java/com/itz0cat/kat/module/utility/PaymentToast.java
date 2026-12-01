package com.itz0cat.kat.module.utility;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.ToastManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

public class PaymentToast implements Toast {
	private static final Identifier TEXTURE = Identifier.ofVanilla("toast/advancement");
	private static final ItemStack EMERALD_ICON = new ItemStack(Items.EMERALD);

	private final Text title;
	private final Text body;
	private final Text totalLine;
	private final long durationMs;
	private final boolean playSound;
	private final int width;
	private final int height;

	private Visibility visibility = Visibility.HIDE;

	public PaymentToast(boolean received, String player, String formattedAmount, String formattedTotal,
						long durationMs, boolean playSound, TextRenderer textRenderer) {
		this.title = Text.literal(received ? "Payment received" : "Payment sent")
			.formatted(Formatting.GREEN, Formatting.BOLD);
		String line2 = received
			? (player + " paid you " + formattedAmount)
			: ("You paid " + player + " " + formattedAmount);
		this.body = Text.literal(line2).formatted(Formatting.WHITE);
		this.totalLine = (formattedTotal != null && !formattedTotal.isEmpty())
			? Text.literal("Total today: " + formattedTotal).formatted(Formatting.GRAY)
			: null;
		this.durationMs = Math.max(1500L, durationMs);
		this.playSound = playSound;

		int maxTextW = 120;
		if (textRenderer != null) {
			maxTextW = Math.max(maxTextW, textRenderer.getWidth(this.title));
			maxTextW = Math.max(maxTextW, textRenderer.getWidth(this.body));
			if (this.totalLine != null) {
				maxTextW = Math.max(maxTextW, textRenderer.getWidth(this.totalLine));
			}
		}
		this.width = Math.max(160, 34 + maxTextW + 10);
		this.height = this.totalLine != null ? 42 : 32;
	}

	@Override
	public Visibility getVisibility() {
		return visibility;
	}

	@Override
	public void update(ToastManager manager, long time) {
		long scaledDuration = (long) (durationMs * manager.getNotificationDisplayTimeMultiplier());
		this.visibility = time >= scaledDuration ? Visibility.HIDE : Visibility.SHOW;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public SoundEvent getSoundEvent() {
		return playSound ? SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP : null;
	}

	@Override
	public void draw(DrawContext context, TextRenderer textRenderer, long startTime) {
		context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, getWidth(), getHeight());
		context.drawItem(EMERALD_ICON, 8, (getHeight() - 16) / 2);

		int textX = 30;
		if (totalLine == null) {
			context.drawText(textRenderer, title, textX, 7, 0xFF55FF55, false);
			context.drawText(textRenderer, body, textX, 18, 0xFFFFFFFF, false);
		} else {
			context.drawText(textRenderer, title, textX, 6, 0xFF55FF55, false);
			context.drawText(textRenderer, body, textX, 17, 0xFFFFFFFF, false);
			context.drawText(textRenderer, totalLine, textX, 28, 0xFFAAAAAA, false);
		}
	}
}
