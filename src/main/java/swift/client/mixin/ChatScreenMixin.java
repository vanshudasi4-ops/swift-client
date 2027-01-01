package swift.client.mixin;

import java.util.List;
import net.minecraft.client.GuiMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import swift.client.SwiftClient;

@Mixin(ChatScreen.class)
public class ChatScreenMixin {
	@Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
	private void swift$copy(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
		if (event.button() != 1 || !SwiftClient.config.on("copychat")) return;
		Minecraft mc = Minecraft.getInstance();
		ChatAccessor chat = (ChatAccessor) mc.gui.getChat();
		List<GuiMessage.Line> lines = chat.swift$lines();

		double scale = mc.options.chatScale().get();
		int lineHeight = (int) (9 * (mc.options.chatLineSpacing().get() + 1));
		double fromBottom = (mc.getWindow().getGuiScaledHeight() - 40 - event.y()) / scale;
		int index = (int) Math.floor(fromBottom / lineHeight) + chat.swift$scroll();
		if (fromBottom < 0 || index < 0 || index >= lines.size()) return;

		// Index 0 is the bottom line, and endOfEntry marks a message's last line
		int start = index;
		while (start > 0 && !lines.get(start).endOfEntry()) start--;
		int end = start + 1;
		while (end < lines.size() && !lines.get(end).endOfEntry()) end++;
		StringBuilder text = new StringBuilder();
		for (int i = end - 1; i >= start; i--) {
			lines.get(i).content().accept((position, style, codePoint) -> {
				text.appendCodePoint(codePoint);
				return true;
			});
			if (i > start) text.append(' ');
		}
		mc.keyboardHandler.setClipboard(text.toString());
		mc.player.displayClientMessage(Component.literal("Message copied"), true);
		cir.setReturnValue(true);
	}
}
