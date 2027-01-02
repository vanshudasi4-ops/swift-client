package swift.client;

import static swift.client.Shapes.*;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Pet models and the way they follow you. Models stand on y = 0, face -z, and up is negative y. */
class Pets {
	static final String[] TYPES = {"Fox", "Kitsune", "Dog", "Cat", "Red Panda", "Axolotl", "Owl", "Ferret", "Mini Dragon", "Spirit Wisp"};
	private static final int KITSUNE = 1, DOG = 2, CAT = 3, PANDA = 4, AXOLOTL = 5, OWL = 6, FERRET = 7, DRAGON = 8, WISP = 9;

	// Where the following pet is in the world
	private static Vec3 position;
	private static float yaw;
	private static long lastFrame, stillSince;
	private static boolean walking;

	enum Mood { WALK, STAND, SIT, SLEEP }

	static void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, Module m) {
		Minecraft mc = Minecraft.getInstance();
		int type = (int) m.get("petType");
		boolean flies = type == OWL || type == DRAGON || type == WISP;
		// The inventory draws the player at full brightness
		boolean preview = light == 15728880 && (mc.screen instanceof CosmeticsScreen || mc.screen instanceof InventoryScreen || mc.screen instanceof CreativeModeInventoryScreen);
		boolean shoulder = preview || (int) m.get("petPlace") == 1;
		float scale = m.get("petScale");
		long now = System.currentTimeMillis();
		Mood mood;

		pose.pushPose();
		if (shoulder) {
			mood = Extras.idleSeconds() >= 30 ? Mood.SLEEP : Mood.SIT;
			if (flies) pose.translate(-0.62F, 0.05F + Mth.sin(now / 350F) * 0.05F, 0);
			// Far enough out that a helmet does not hide it
			else pose.translate(-0.47F, 0, -0.08F);
			scale *= 0.65F;
		} else {
			var player = mc.player;
			if (player.isSwimming() || player.isFallFlying() || player.isSleeping()) {
				pose.popPose();
				return;
			}
			float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			Vec3 at = player.getPosition(partial);
			follow(at, state.bodyRot, m.get("petDistance"), now);
			mood = walking ? Mood.WALK : Extras.idleSeconds() >= 30 ? Mood.SLEEP : now - stillSince > 4000 ? Mood.SIT : Mood.STAND;

			// World offset from the player, turned into model space
			double dx = position.x - at.x, dy = position.y - at.y, dz = position.z - at.z;
			double turn = Math.toRadians(180 - state.bodyRot);
			float vx = (float) ((dx * Math.cos(turn) - dz * Math.sin(turn)) / 0.9375);
			float vz = (float) ((dx * Math.sin(turn) + dz * Math.cos(turn)) / 0.9375);
			float hover = flies && mood != Mood.SLEEP ? 1.1F + Mth.sin(now / 350F) * 0.08F : 0;
			pose.translate(-vx, 1.5F - (float) (dy / 0.9375) - hover, vz);
			pose.mulPose(Axis.YP.rotationDegrees(Mth.wrapDegrees(yaw - state.bodyRot)));
		}
		pose.scale(scale, scale, scale);
		int variant = variant(m, type);
		float time = (now % 1000000) / 1000F;
		out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, b) -> model(b, p, type, variant, m, mood, time));
		pose.popPose();
	}

	static void model(VertexConsumer b, PoseStack.Pose p, int type, int variant, Module m, Mood mood, float time) {
		if (type == OWL) owl(b, p, variant, mood, time);
		else if (type == WISP) wisp(b, p, hsv(m.get("petHue"), 0.6F), mood, time);
		else walker(b, p, type, variant, m, mood, time);
	}

	static int variant(Module m, int type) {
		String key = switch (type) {
			case 0 -> "var_0";
			case KITSUNE, DOG, CAT, AXOLOTL, OWL, FERRET -> "var_" + type;
			default -> null;
		};
		return key == null ? 0 : (int) m.get(key);
	}

	private static void follow(Vec3 player, float bodyRot, float distance, long now) {
		double angle = Math.toRadians(bodyRot);
		// Behind the player and a little to the right
		double fx = -Math.sin(angle), fz = Math.cos(angle);
		Vec3 target = new Vec3(player.x - fx * distance - fz * 0.7, player.y, player.z - fz * distance + fx * 0.7);
		float dt = Math.min(0.1F, (now - lastFrame) / 1000F);
		lastFrame = now;
		if (position == null || position.distanceToSqr(player) > 64) {
			position = target;
			yaw = bodyRot;
			stillSince = now;
			return;
		}
		double dx = target.x - position.x, dz = target.z - position.z;
		double gap = Math.sqrt(dx * dx + dz * dz);
		// A little slack, so it does not shuffle every time you turn your head
		walking = walking ? gap > 0.15 : gap > 0.5;
		if (walking) {
			float ease = 1 - (float) Math.exp(-dt * 4);
			position = position.add(dx * ease, 0, dz * ease);
			float heading = (float) Math.toDegrees(Math.atan2(-dx, dz));
			yaw += Mth.wrapDegrees(heading - yaw) * Math.min(1, dt * 10);
			stillSince = now;
		}
		position = new Vec3(position.x, Mth.lerp(1 - Math.exp(-dt * 8), position.y, player.y), position.z);
	}

	private record Coat(int body, int belly, int legs, int ears, int tail, int tip, int eyes) {}

	private static Coat coat(int type, int variant, Module m) {
		return switch (type) {
			case 0 -> variant == 1 ? new Coat(0xEEF2FA, 0xFFFFFF, 0xDDE3EE, 0xC9D2E2, 0xEEF2FA, 0xFFFFFF, 0x243044)
					: new Coat(0xE8772E, 0xFFF1DF, 0x3A2418, 0x3A2418, 0xE8772E, 0xFFF6EA, 0x1E120A);
			case KITSUNE -> variant == 1 ? new Coat(0xF6C453, 0xFFF3CF, 0xC9922E, 0xE5564B, 0xF6C453, 0xFFF9E0, 0x8A1C1C)
					: new Coat(0xF4F0FF, 0xFFFFFF, 0xD9D0F2, 0xA98BFF, 0xF4F0FF, 0x8FD8FF, 0x5B21B6);
			case DOG -> switch (variant) {
				case 1 -> new Coat(0x6B7280, 0xF5F5F5, 0xF5F5F5, 0x4B5563, 0x6B7280, 0xF5F5F5, 0x38BDF8);
				case 2 -> new Coat(0xF4F4F4, 0xFFFFFF, 0xEDEDED, 0x222222, 0xF4F4F4, 0x222222, 0x22150C);
				case 3 -> new Coat(0xD9A441, 0xF0CC85, 0xC8923A, 0xB57E2E, 0xD9A441, 0xF0CC85, 0x2A1A0A);
				default -> new Coat(0xD98E45, 0xFBEBD4, 0xFBEBD4, 0xC07832, 0xD98E45, 0xFBEBD4, 0x1E120A);
			};
			case CAT -> switch (variant) {
				case 1 -> new Coat(0xF5F1EA, 0xFFFFFF, 0xF5F1EA, 0xE08A3A, 0x2B2B2B, 0xE08A3A, 0x2E7D32);
				case 2 -> new Coat(0x1C1B22, 0x2A2933, 0x1C1B22, 0x1C1B22, 0x1C1B22, 0x2A2933, 0xFFD23F);
				case 3 -> new Coat(0xEADFC8, 0xF5EEDF, 0x4A342A, 0x4A342A, 0x4A342A, 0x3A281F, 0x3B82F6);
				default -> new Coat(0x9C8466, 0xD9C8AE, 0x8A7357, 0x8A7357, 0x9C8466, 0x5A4632, 0x5C7A29);
			};
			case PANDA -> new Coat(0xB4492A, 0x3B1F18, 0x3B1F18, 0xF6E7D8, 0xB4492A, 0x6E2A18, 0x1A0C08);
			case AXOLOTL -> switch (variant) {
				case 1 -> new Coat(0xF9CB45, 0xFDE79A, 0xF9CB45, 0xF08A3C, 0xF9CB45, 0xFDE79A, 0x2A1A00);
				case 2 -> new Coat(0x5B8DEF, 0x9BC0FF, 0x5B8DEF, 0x8B5CF6, 0x5B8DEF, 0x9BC0FF, 0x0B1530);
				default -> new Coat(0xF7A8C4, 0xFFD3E2, 0xF7A8C4, 0xE0527F, 0xF7A8C4, 0xFFD3E2, 0x2A0A18);
			};
			case FERRET -> variant == 1 ? new Coat(0xF7F1E1, 0xFFFBF0, 0xEFE6D0, 0xF0D9C8, 0xF7F1E1, 0xFFFBF0, 0xB91C1C)
					: new Coat(0x8A6A4A, 0xE8D9BF, 0x3B2A1E, 0x3B2A1E, 0x5A4030, 0x2E2018, 0x120A05);
			default -> {
				int color = hsv(m.get("petHue"), 0.6F);
				yield new Coat(color, mix(color, 0xFFFFFF, 0.6F), mix(color, 0, 0.35F), mix(color, 0xFFFFFF, 0.5F), color, mix(color, 0xFFFFFF, 0.6F), 0x140A28);
			}
		};
	}

	/** Every four-legged pet: the shape changes with the type, the colors with the coat. */
	private static void walker(VertexConsumer b, PoseStack.Pose p, int type, int variant, Module m, Mood mood, float time) {
		Coat c = coat(type, variant, m);
		boolean sleep = mood == Mood.SLEEP, sit = mood == Mood.SIT, walk = mood == Mood.WALK;
		float legs = type == FERRET || type == AXOLOTL ? 0.06F : type == DOG ? 0.13F : 0.1F;
		float length = type == FERRET ? 0.42F : type == AXOLOTL ? 0.3F : 0.32F;
		float width = type == FERRET ? 0.12F : type == PANDA ? 0.2F : 0.17F;
		float tall = type == FERRET || type == AXOLOTL ? 0.11F : 0.15F;
		float drop = sleep ? legs : 0;
		float breathe = Mth.sin(time * (sleep ? 2 : 3)) * (sleep ? 0.012F : 0.004F);
		float back = length / 2, front = -length / 2;
		float bodyTop = -legs - tall + drop - breathe;
		float rear = sit ? legs * 0.75F : 0;

		// Body in two halves so the back end can drop when sitting
		box(b, p, -width / 2, bodyTop, front, width, tall + breathe, length / 2 + 0.01F, c.body, 255);
		box(b, p, -width / 2, bodyTop + rear, 0, width, tall + breathe, back, c.body, 255);
		box(b, p, -width / 2 + 0.02F, bodyTop + tall - 0.035F, front - 0.004F, width - 0.04F, 0.04F, length * 0.55F, c.belly, 255);

		if (!sleep) {
			for (int i = 0; i < 4; i++) {
				float x = (i % 2 == 0 ? -1 : 1) * (width / 2 - 0.03F), z = i < 2 ? front + 0.05F : back - 0.05F;
				float swing = walk ? Mth.sin(time * 11 + (i == 0 || i == 3 ? 0 : Mth.PI)) * 0.045F : 0;
				float lift = walk ? Math.max(0, swing) * 0.5F : 0;
				float height = i >= 2 && sit ? legs - rear : legs;
				box(b, p, x - 0.025F, -height - lift, z - 0.025F + swing, 0.05F, height, i >= 2 && sit ? 0.1F : 0.05F, c.legs, 255);
			}
		}

		// Head: lowered onto the ground when asleep
		float hw = type == AXOLOTL ? 0.23F : 0.19F, hh = type == AXOLOTL ? 0.13F : 0.16F;
		float hy = sleep ? -hh : bodyTop - hh * 0.55F + (walk ? Mth.sin(time * 11) * 0.008F : 0);
		float hz = front - 0.13F;
		box(b, p, -hw / 2, hy, hz, hw, hh, 0.16F, type == PANDA ? c.body : c.body, 255);
		// Muzzle and nose
		float muzzle = type == DOG ? 0.07F : type == CAT || type == PANDA ? 0.035F : type == AXOLOTL ? 0.02F : 0.065F;
		box(b, p, -0.045F, hy + hh - 0.065F, hz - muzzle, 0.09F, 0.06F, muzzle, c.belly, 255);
		if (type != AXOLOTL) box(b, p, -0.018F, hy + hh - 0.068F, hz - muzzle - 0.012F, 0.036F, 0.025F, 0.014F, 0x1A1014, 255);
		for (int side = -1; side <= 1; side += 2) {
			float eye = side * hw * 0.28F;
			if (sleep) {
				box(b, p, eye - 0.022F, hy + 0.07F, hz - 0.006F, 0.044F, 0.008F, 0.006F, 0x140A18, 255);
			} else {
				float blink = (time % 4) > 3.85F ? 0.008F : 0.034F;
				box(b, p, eye - 0.018F, hy + 0.05F, hz - 0.006F, 0.036F, blink, 0.006F, c.eyes, 255);
				box(b, p, eye - 0.012F, hy + 0.054F, hz - 0.009F, 0.01F, Math.min(0.01F, blink), 0.003F, 0xFFFFFF, 255);
			}
			float ear = side * (hw / 2 - 0.035F);
			if (type == AXOLOTL) {
				for (int g = 0; g < 3; g++) {
					float sway = Mth.sin(time * 2 + g) * 0.012F;
					box(b, p, side > 0 ? hw / 2 : -hw / 2 - 0.07F, hy - 0.01F + g * 0.04F + sway, hz + 0.08F, 0.07F, 0.022F, 0.022F, c.ears, 255);
				}
			} else if (type == DOG && variant >= 2) {
				box(b, p, side > 0 ? hw / 2 : -hw / 2 - 0.035F, hy + 0.01F, hz + 0.05F, 0.035F, 0.11F, 0.07F, c.ears, 255);
			} else if (type == PANDA || type == FERRET) {
				box(b, p, ear - 0.035F, hy - 0.045F, hz + 0.05F, 0.07F, 0.05F, 0.03F, c.ears, 255);
			} else {
				// Pointed ears in two steps
				float h = type == KITSUNE || type == 0 ? 0.055F : 0.04F;
				box(b, p, ear - 0.032F, hy - h, hz + 0.06F, 0.064F, h, 0.035F, type == CAT && variant != 3 ? c.body : c.ears, 255);
				box(b, p, ear - 0.017F, hy - h * 1.8F, hz + 0.065F, 0.034F, h * 0.8F, 0.025F, c.ears, 255);
			}
		}

		tail(b, p, type, c, mood, time, back, bodyTop + rear + 0.03F);
		markings(b, p, type, variant, c, width, length, bodyTop, tall, hw, hy, hz);

		if (type == DOG || type == CAT) {
			int collar = hsv(m.get("collarHue"), 0.8F);
			box(b, p, -width / 2 - 0.008F, bodyTop - 0.008F, front - 0.006F, width + 0.016F, tall + 0.012F, 0.035F, collar, 255);
			box(b, p, -0.022F, bodyTop + tall - 0.015F, front - 0.025F, 0.044F, 0.044F, 0.02F, 0xFFD23F, 255);
		}
		if (type == DRAGON) {
			for (int side = -1; side <= 1; side += 2) {
				float lift = sleep ? -0.08F : Mth.sin(time * (walk ? 14 : 9)) * 0.1F;
				quad(b, p, c.legs, 235, side * width / 2, bodyTop, -0.06F, side * 0.34F, bodyTop - 0.1F - lift, 0,
						side * 0.3F, bodyTop + 0.03F - lift * 0.5F, 0.08F, side * width / 2, bodyTop + 0.05F, 0.08F);
				box(b, p, side * 0.055F - 0.015F, hy - 0.09F, hz + 0.09F, 0.03F, 0.09F, 0.03F, c.belly, 255);
			}
		}
		if (sleep) zzz(b, p, hy, hz, time);
	}

	private static void tail(VertexConsumer b, PoseStack.Pose p, int type, Coat c, Mood mood, float time, float back, float y) {
		boolean sleep = mood == Mood.SLEEP;
		float wag = sleep ? 0 : Mth.sin(time * (type == DOG ? 12 : mood == Mood.WALK ? 7 : 3.5F));
		if (type == KITSUNE) {
			for (int t = -2; t <= 2; t++) {
				float sway = sleep ? 0 : Mth.sin(time * 2.2F + t) * 0.03F;
				for (int i = 0; i < 4; i++) {
					float size = 0.06F + Mth.sin((i + 1) * Mth.PI / 5) * 0.035F;
					float x = t * 0.055F * (i + 1) + sway * i, up = (0.075F - Math.abs(t) * 0.012F) * i * (sleep ? 0.2F : 1);
					box(b, p, x - size / 2, y - up - size / 2, back + i * 0.062F - 0.01F, size, size, 0.07F, i == 3 ? c.tip : c.tail, 255);
					if (i == 3) box(b, p, x - size * 0.8F, y - up - size * 0.8F, back + i * 0.062F - 0.03F, size * 1.6F, size * 1.6F, 0.11F, c.tip, 55);
				}
			}
			// Spirit motes drifting up around it
			for (int i = 0; i < 6; i++) {
				float life = (time * 0.35F + i * 0.17F) % 1, a = i * 1.05F + time;
				box(b, p, Mth.cos(a) * 0.28F, -life * 0.55F, Mth.sin(a) * 0.28F, 0.022F, 0.022F, 0.022F, c.tip, (int) (220 * (1 - life)));
			}
			return;
		}
		int parts = type == CAT || type == FERRET || type == DRAGON ? 5 : 4;
		for (int i = 0; i < parts; i++) {
			float size = switch (type) {
				case 0, PANDA -> 0.07F + Mth.sin((i + 1) * Mth.PI / (parts + 1)) * 0.035F;
				case CAT -> 0.045F;
				case DRAGON -> 0.08F - i * 0.012F;
				default -> 0.055F;
			};
			// Dogs and cats carry it up; asleep it curls round the side
			float up = sleep || type == AXOLOTL || type == FERRET ? 0 : i * (type == DOG || type == CAT ? 0.05F : 0.022F);
			float x = sleep ? i * 0.045F : wag * 0.018F * i;
			float z = back + (sleep ? i * 0.02F : i * (type == DOG || type == CAT ? 0.035F : 0.062F)) - 0.01F;
			int color = i == parts - 1 ? c.tip : type == PANDA && i % 2 == 1 ? c.tip : c.tail;
			float ty = sleep ? -size : y - up;
			if (type == AXOLOTL) box(b, p, x - 0.012F, ty - 0.01F, z, 0.024F, 0.08F - i * 0.01F, 0.065F, color, 255);
			else box(b, p, x - size / 2, ty, z, size, size, 0.07F, color, 255);
		}
	}

	private static void markings(VertexConsumer b, PoseStack.Pose p, int type, int variant, Coat c,
			float width, float length, float top, float tall, float hw, float hy, float hz) {
		float x = width / 2 + 0.004F, front = -length / 2;
		if (type == CAT && variant == 0) {
			for (int i = 0; i < 4; i++) box(b, p, -x, top - 0.004F, front + 0.05F + i * 0.07F, x * 2, tall * 0.55F, 0.025F, c.tip, 255);
			for (int i = -1; i <= 1; i++) box(b, p, i * 0.035F - 0.008F, hy - 0.004F, hz - 0.004F, 0.016F, 0.045F, 0.1F, c.tip, 255);
		} else if (type == CAT && variant == 1) {
			box(b, p, -x, top - 0.005F, front + 0.04F, x, tall * 0.6F, 0.11F, 0xE08A3A, 255);
			box(b, p, 0, top - 0.005F, front + 0.17F, x, tall * 0.7F, 0.1F, 0x2B2B2B, 255);
			box(b, p, -hw / 2 - 0.004F, hy - 0.004F, hz - 0.002F, hw * 0.4F, 0.06F, 0.12F, 0x2B2B2B, 255);
		} else if (type == CAT && variant == 3) {
			box(b, p, -0.06F, hy + 0.045F, hz - 0.002F, 0.12F, 0.09F, 0.003F, c.legs, 255);
		} else if (type == DOG && variant == 2) {
			float[][] spots = {{-1, 0.03F, -0.08F}, {1, 0.07F, 0.02F}, {-1, 0.08F, 0.07F}, {1, 0.02F, -0.1F}, {-1, 0.04F, 0.11F}};
			for (float[] s : spots) box(b, p, s[0] * x - 0.004F, top + s[1], s[2], 0.008F, 0.04F, 0.04F, 0x222222, 255);
			for (float[] s : spots) box(b, p, s[0] * 0.04F - 0.018F, top - 0.006F, s[2] + 0.02F, 0.036F, 0.006F, 0.036F, 0x222222, 255);
		} else if (type == DOG && variant == 1) {
			box(b, p, -0.05F, hy + 0.04F, hz - 0.003F, 0.1F, 0.12F, 0.003F, 0xF5F5F5, 255);
		} else if (type == PANDA) {
			for (int side = -1; side <= 1; side += 2) {
				box(b, p, side * 0.055F - 0.025F, hy + 0.02F, hz - 0.004F, 0.05F, 0.025F, 0.004F, c.ears, 255);
				box(b, p, side * hw / 2 - 0.012F, hy + 0.08F, hz - 0.004F, 0.024F, 0.07F, 0.08F, c.ears, 255);
			}
		} else if (type == FERRET && variant == 0) {
			box(b, p, -hw / 2 - 0.003F, hy + 0.04F, hz - 0.003F, hw + 0.006F, 0.05F, 0.07F, c.legs, 255);
		}
	}

	private static void owl(VertexConsumer b, PoseStack.Pose p, int variant, Mood mood, float time) {
		int body = variant == 1 ? 0xF3F4F8 : 0x7A5230, belly = variant == 1 ? 0xFFFFFF : 0xD9B98C, dark = variant == 1 ? 0x9CA3B8 : 0x4A2F1A;
		boolean sleep = mood == Mood.SLEEP, flying = mood == Mood.WALK || mood == Mood.STAND;
		box(b, p, -0.1F, -0.24F, -0.07F, 0.2F, 0.2F, 0.16F, body, 255);
		box(b, p, -0.07F, -0.2F, -0.08F, 0.14F, 0.14F, 0.012F, belly, 255);
		box(b, p, -0.12F, -0.4F, -0.09F, 0.24F, 0.17F, 0.19F, body, 255);
		for (int side = -1; side <= 1; side += 2) {
			box(b, p, side * 0.057F - 0.048F, -0.375F, -0.098F, 0.096F, 0.1F, 0.01F, belly, 255);
			if (sleep) {
				box(b, p, side * 0.057F - 0.028F, -0.322F, -0.105F, 0.056F, 0.009F, 0.006F, 0x201008, 255);
			} else {
				box(b, p, side * 0.057F - 0.03F, -0.35F, -0.105F, 0.06F, 0.06F, 0.008F, 0xFFC531, 255);
				box(b, p, side * 0.057F - 0.015F, -0.338F, -0.111F, 0.03F, 0.035F, 0.006F, 0x140A05, 255);
			}
			box(b, p, side * 0.085F - 0.025F, -0.45F, -0.05F, 0.05F, 0.055F, 0.05F, dark, 255);
			box(b, p, side * 0.045F - 0.025F, -0.045F, -0.06F, 0.05F, 0.045F, 0.07F, 0xE8A33A, 255);
			float lift = flying ? Mth.sin(time * 10) * 0.12F : -0.01F;
			float reach = flying ? 0.3F : 0.135F;
			quad(b, p, dark, 250, side * 0.1F, -0.23F, -0.03F, side * reach, -0.2F - lift, 0.02F,
					side * (reach - 0.03F), -0.08F - lift, 0.05F, side * 0.1F, -0.07F, 0.03F);
		}
		box(b, p, -0.018F, -0.3F, -0.125F, 0.036F, 0.045F, 0.035F, 0xE8A33A, 255);
		box(b, p, -0.05F, -0.07F, 0.08F, 0.1F, 0.07F, 0.04F, dark, 255);
		if (sleep) zzz(b, p, -0.4F, -0.05F, time);
	}

	private static void wisp(VertexConsumer b, PoseStack.Pose p, int color, Mood mood, float time) {
		float pulse = 0.5F + 0.5F * Mth.sin(time * (mood == Mood.SLEEP ? 1.5F : 4));
		float y = -0.25F + Mth.sin(time * 2) * 0.04F;
		int bright = mix(color, 0xFFFFFF, 0.7F);
		box(b, p, -0.06F, y - 0.06F, -0.06F, 0.12F, 0.12F, 0.12F, bright, 255);
		for (int i = 1; i <= 2; i++) {
			float s = 0.06F + i * 0.04F + pulse * 0.015F;
			box(b, p, -s, y - s, -s, s * 2, s * 2, s * 2, color, 70 / i);
		}
		for (int side = -1; side <= 1; side += 2) {
			box(b, p, side * 0.028F - 0.01F, y - 0.02F, -0.068F, 0.02F, mood == Mood.SLEEP ? 0.006F : 0.035F, 0.008F, 0x1A1030, 255);
		}
		// Trail and orbiting sparks
		for (int i = 0; i < 5; i++) {
			float s = 0.07F - i * 0.012F;
			box(b, p, Mth.sin(time * 3 - i) * 0.03F * i, y + 0.02F * i, 0.08F + i * 0.06F, s, s, s, color, 200 - i * 35);
			float a = time * 2.5F + i * Mth.TWO_PI / 5;
			box(b, p, Mth.cos(a) * 0.19F, y + Mth.sin(a * 2) * 0.05F, Mth.sin(a) * 0.19F, 0.022F, 0.022F, 0.022F, bright, 230);
		}
		if (mood == Mood.SLEEP) zzz(b, p, y - 0.1F, 0, time);
	}

	/** Little Z's rising from a sleeping pet. */
	private static void zzz(VertexConsumer b, PoseStack.Pose p, float y, float z, float time) {
		for (int i = 0; i < 3; i++) {
			float life = (time * 0.4F + i / 3F) % 1;
			float s = 0.012F + life * 0.012F, x = 0.08F + life * 0.14F, top = y - 0.05F - life * 0.28F;
			int alpha = (int) (255 * (1 - life));
			box(b, p, x, top, z, s * 3, s, s, 0xFFFFFF, alpha);
			box(b, p, x + s, top + s, z, s, s, s, 0xFFFFFF, alpha);
			box(b, p, x, top + s * 2, z, s * 3, s, s, 0xFFFFFF, alpha);
		}
	}
}
