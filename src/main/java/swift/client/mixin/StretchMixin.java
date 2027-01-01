package swift.client.mixin;

import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import swift.client.Modules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class StretchMixin {
	// Only the world uses this matrix; the held item and HUD have their own
	@Inject(method = "getProjectionMatrix", at = @At("RETURN"))
	private void swift$stretch(float fov, CallbackInfoReturnable<Matrix4f> cir) {
		if (Modules.on("stretch") && !Modules.on("vanilla")) {
			Matrix4f m = cir.getReturnValue();
			m.m00(m.m00() * Modules.of("stretch").get("amount"));
		}
	}
}
