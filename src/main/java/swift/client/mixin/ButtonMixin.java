package swift.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import swift.client.Modules;
import swift.client.Ui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractButton.class)
public class ButtonMixin {
	@Inject(method = "renderDefaultSprite", at = @At("HEAD"), cancellable = true)
	private void swift$glass(GuiGraphics g, CallbackInfo ci) {
		if (!Modules.on("mainmenu") || Modules.on("vanilla")) return;
		AbstractWidget w = (AbstractWidget) (Object) this;
		boolean hover = w.active && w.isHoveredOrFocused();
		Ui.panel(g, w.getX(), w.getY(), w.getWidth(), w.getHeight(), 6, w.active ? 0.85F : 0.4F,
				hover ? Ui.PURPLE : 0x2A1A4F, true, Ui.PURPLE);
		ci.cancel();
	}
}
