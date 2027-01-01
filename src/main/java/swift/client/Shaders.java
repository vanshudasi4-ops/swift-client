package swift.client;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.serialization.JsonOps;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostChainConfig;
import net.minecraft.resources.Identifier;
import swift.client.mixin.ShaderManagerAccessor;

/** Builds the post effects in code so their sliders can be any value. */
public class Shaders {
	private static final class Effect {
		String key = "";
		PostChain chain;
	}

	private static final Effect COLOR = new Effect(), BLUR = new Effect();
	public static String lastError;

	public static void apply(GraphicsResourceAllocator pool) {
		if (SwiftClient.config == null || Modules.on("vanilla")) return;
		Module color = Modules.of("saturation"), blur = Modules.of("motionblur");
		if (color.on()) run(COLOR, "color", colorJson(color), pool);
		if (blur.on()) run(BLUR, "blur", blurJson(blur), pool);
	}

	private static void run(Effect effect, String name, String json, GraphicsResourceAllocator pool) {
		Minecraft mc = Minecraft.getInstance();
		if (!json.equals(effect.key)) {
			effect.key = json;
			if (effect.chain != null) effect.chain.close();
			effect.chain = null;
			try {
				PostChainConfig config = PostChainConfig.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(json)).getOrThrow();
				effect.chain = PostChain.load(config, mc.getTextureManager(), LevelTargetBundle.MAIN_TARGETS,
						Identifier.fromNamespaceAndPath("swiftclient", name),
						((ShaderManagerAccessor) mc.getShaderManager()).swift$projection());
			} catch (Exception e) {
				lastError = e.toString();
				System.err.println("[Swift] Shader failed: " + e);
			}
		}
		if (effect.chain != null) effect.chain.process(mc.getMainRenderTarget(), pool);
	}

	private static String pass(String shader, String inputs, String output, String block, String uniforms) {
		return "{\"vertex_shader\":\"minecraft:core/screenquad\",\"fragment_shader\":\"" + shader + "\",\"inputs\":[" + inputs
				+ "],\"output\":\"" + output + "\",\"uniforms\":{\"" + block + "\":[" + uniforms + "]}}";
	}

	private static String in(String name, String target) {
		return "{\"sampler_name\":\"" + name + "\",\"target\":\"" + target + "\"}";
	}

	private static String number(String name, float value) {
		return String.format(Locale.ROOT, "{\"name\":\"%s\",\"type\":\"float\",\"value\":%.2f}", name, value);
	}

	private static String copy(String from, String to) {
		return pass("minecraft:post/blit", in("In", from), to, "BlitConfig",
				"{\"name\":\"ColorModulate\",\"type\":\"vec4\",\"value\":[1.0,1.0,1.0,1.0]}");
	}

	private static String colorJson(Module m) {
		return "{\"targets\":{\"swap\":{}},\"passes\":["
				+ pass("swiftclient:post/color", in("In", "minecraft:main"), "swap", "ColorAdjust",
						number("Saturation", m.get("saturation")) + "," + number("Contrast", m.get("contrast")) + "," + number("Brightness", m.get("brightness")))
				+ "," + copy("swap", "minecraft:main") + "]}";
	}

	private static String blurJson(Module m) {
		return "{\"targets\":{\"swap\":{},\"previous\":{\"persistent\":true}},\"passes\":["
				+ pass("swiftclient:post/motion_blur", in("In", "minecraft:main") + "," + in("Prev", "previous"), "swap",
						"MotionBlurConfig", number("Amount", m.get("strength")))
				+ "," + copy("swap", "previous") + "," + copy("swap", "minecraft:main") + "]}";
	}
}
