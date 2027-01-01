package swift.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import swift.client.LoadingArt;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
	@Shadow private float currentProgress;
	@Shadow private long fadeOutStart;

	// Drawn over the vanilla splash, which keeps doing the actual loading work
	@Inject(method = "render", at = @At("TAIL"))
	private void swift$splash(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		LoadingArt.draw(g, currentProgress, fadeOutStart);
	}
}
