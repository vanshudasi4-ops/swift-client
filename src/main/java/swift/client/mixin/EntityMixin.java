package swift.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import swift.client.SwiftClient;

@Mixin(Entity.class)
public class EntityMixin {
	// While freelooking, mouse movement turns the camera and not the player
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void swift$freelook(double yaw, double pitch, CallbackInfo ci) {
		if (SwiftClient.freelooking && (Object) this == Minecraft.getInstance().player) {
			SwiftClient.freeYaw += (float) yaw * 0.15F;
			SwiftClient.freePitch = Mth.clamp(SwiftClient.freePitch + (float) pitch * 0.15F, -90.0F, 90.0F);
			ci.cancel();
		}
	}
}
