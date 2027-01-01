package swift.client.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Shadow;
import swift.client.MainMenu;
import swift.client.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public class BackgroundMixin {
	@Shadow public int width;
	@Shadow public int height;

	@Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
	private void swift$background(GuiGraphics g, float delta, CallbackInfo ci) {
		if (Modules.on("mainmenu") && !Modules.on("vanilla")) {
			MainMenu.background(g, width, height, 1);
			ci.cancel();
		}
	}
}
