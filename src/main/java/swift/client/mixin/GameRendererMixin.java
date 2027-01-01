package swift.client.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import swift.client.SwiftClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void swift$zoom(CallbackInfoReturnable<Float> cir) {
		if (SwiftClient.isZooming()) cir.setReturnValue(cir.getReturnValueF() / 4.0F);
	}
}
