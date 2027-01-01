package swift.client.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import swift.client.SwiftClient;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
	// Keeps server time updates from undoing the Time Changer
	@ModifyVariable(method = "setTimeFromServer", at = @At("HEAD"), argsOnly = true, ordinal = 1)
	private long swift$time(long dayTime) {
		long fixed = SwiftClient.fixedTime();
		return fixed < 0 ? dayTime : fixed;
	}
}
