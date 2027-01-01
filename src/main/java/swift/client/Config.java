package swift.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
	public static class Waypoint {
		String name, dimension;
		int x, y, z;
	}

	public Map<String, Boolean> enabled = new HashMap<>();
	public Map<String, Map<String, Float>> values = new HashMap<>();
	public Map<String, int[]> positions = new HashMap<>();
	public Map<String, Integer> toggleKeys = new HashMap<>();
	public List<Waypoint> waypoints = new ArrayList<>();
	/** Brightness to return to when Fullbright is turned off. */
	double gammaBefore = 0.5;
	public String nick = "Player";
	public Boost.Saved saved;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("swiftclient-3.json");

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

	public void save() {
		try {
			Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(this));
		} catch (IOException e) {
			System.err.println("[Swift] Could not save config: " + e);
		}
	}
}
