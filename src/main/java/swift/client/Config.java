package swift.client;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public boolean vanillaUi = false;
	public boolean fpsBoost = false;
	public boolean fps = true, cps = true, keys = true, armor = true, potions = true;
	public boolean zoom = true, sprint = false, fullbright = false;
	// HUD positions: x, y
	public int[] fpsPos = {6, 6}, cpsPos = {6, 22}, keysPos = {6, 40}, armorPos = {6, 116}, potionPos = {90, 6};
	// Settings saved before the FPS boost, so they can be restored
	public Boost.Saved saved;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("swiftclient.json");

	static Config load() {
		try {
			if (Files.exists(FILE)) {
				Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
				if (c != null) return c;
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[Swift] Could not read config: " + e);
		}
		return new Config();
	}

	void save() {
		try {
			Files.writeString(FILE, new Gson().toJson(this));
		} catch (IOException e) {
			System.err.println("[Swift] Could not save config: " + e);
		}
	}
}
