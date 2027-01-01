package swift.client.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import swift.client.SwiftClient;

@Mixin(Camera.class)
public class CameraMixin {
	@ModifyArgs(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setRotation(FF)V"))
	private void swift$freelook(Args args) {
		if (SwiftClient.freelooking) {
			args.set(0, SwiftClient.freeYaw);
			args.set(1, SwiftClient.freePitch);
		}
	}
}
