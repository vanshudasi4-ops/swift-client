package swift.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import swift.client.mixin.OptionInstanceAccessor;

/** Sets brightness (gamma) to 1500, both in game and in options.txt. */
public class Fullbright {
	private static final double BRIGHT = 1500;

	static void tick(Minecraft mc) {
		OptionInstance<Double> gamma = mc.options.gamma();
		if (Modules.on("fullbright")) {
			if (gamma.get() == BRIGHT) return;
			if (gamma.get() <= 1) SwiftClient.config.gammaBefore = gamma.get();
			// set() refuses anything above 100%, so write the field itself
			((OptionInstanceAccessor) (Object) gamma).swift$setValue(BRIGHT);
		} else {
			if (gamma.get() <= 1) return;
			gamma.set(SwiftClient.config.gammaBefore);
		}
		mc.options.save();
		SwiftClient.config.save();
	}

	/** Vanilla leaves out an out-of-range value when saving, so put the line back. */
	public static void writeOption() {
		if (SwiftClient.config == null || !Modules.on("fullbright")) return;
		Path file = Minecraft.getInstance().gameDirectory.toPath().resolve("options.txt");
		try {
			List<String> lines = new ArrayList<>(Files.readAllLines(file));
			lines.removeIf(line -> line.startsWith("gamma:"));
			lines.add("gamma:1500.0");
			Files.write(file, lines);
		} catch (Exception e) {
			System.err.println("[Swift] Could not write options.txt: " + e);
		}
	}
}
