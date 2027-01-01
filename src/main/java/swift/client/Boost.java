package swift.client;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;

public class Boost {
	public static class Saved {
		int render, simulation, blend, maxFps;
		double entityDistance;
		boolean vsync, shadows, ao;
		ParticleStatus particles;
		CloudStatus clouds;
	}

	static void set(boolean on) {
		Options o = Minecraft.getInstance().options;
		Config c = SwiftClient.config;
		if (on) {
			Saved s = new Saved();
			s.render = o.renderDistance().get();
			s.simulation = o.simulationDistance().get();
			s.blend = o.biomeBlendRadius().get();
			s.maxFps = o.framerateLimit().get();
			s.entityDistance = o.entityDistanceScaling().get();
			s.vsync = o.enableVsync().get();
			s.shadows = o.entityShadows().get();
			s.ao = o.ambientOcclusion().get();
			s.particles = o.particles().get();
			s.clouds = o.cloudStatus().get();
			c.saved = s;

			o.renderDistance().set(Math.min(s.render, 6));
			o.simulationDistance().set(5);
			o.biomeBlendRadius().set(0);
			o.framerateLimit().set(260);
			o.entityDistanceScaling().set(0.5);
			o.enableVsync().set(false);
			o.entityShadows().set(false);
			o.ambientOcclusion().set(false);
			o.particles().set(ParticleStatus.MINIMAL);
			o.cloudStatus().set(CloudStatus.OFF);
		} else if (c.saved != null) {
			Saved s = c.saved;
			o.renderDistance().set(s.render);
			o.simulationDistance().set(s.simulation);
			o.biomeBlendRadius().set(s.blend);
			o.framerateLimit().set(s.maxFps);
			o.entityDistanceScaling().set(s.entityDistance);
			o.enableVsync().set(s.vsync);
			o.entityShadows().set(s.shadows);
			o.ambientOcclusion().set(s.ao);
			o.particles().set(s.particles);
			o.cloudStatus().set(s.clouds);
			c.saved = null;
		}
		c.fpsBoost = on;
		o.save();
	}
}
