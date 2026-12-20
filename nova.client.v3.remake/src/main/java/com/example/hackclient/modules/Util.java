package com.example.hackclient.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public final class Util {
	private static final MinecraftClient mc = MinecraftClient.getInstance();

	public static boolean moving() {
		GameOptions o = mc.options;
		return o.forwardKey.isPressed() || o.backKey.isPressed() || o.leftKey.isPressed() || o.rightKey.isPressed();
	}

	/** Sets horizontal velocity along the player's input direction, keeps Y. */
	public static void setHSpeed(double speed) {
		ClientPlayerEntity p = mc.player;
		GameOptions o = mc.options;
		double f = (o.forwardKey.isPressed() ? 1 : 0) - (o.backKey.isPressed() ? 1 : 0);
		double s = (o.leftKey.isPressed() ? 1 : 0) - (o.rightKey.isPressed() ? 1 : 0);
		Vec3d v = p.getVelocity();
		if (f == 0 && s == 0) {
			p.setVelocity(0, v.y, 0);
			return;
		}
		double yaw = Math.toRadians(p.getYaw());
		double sin = Math.sin(yaw), cos = Math.cos(yaw);
		double dx = -sin * f + cos * s;
		double dz = cos * f + sin * s;
		double len = Math.sqrt(dx * dx + dz * dz);
		p.setVelocity(dx / len * speed, v.y, dz / len * speed);
	}

	public static float[] rotations(Vec3d from, Vec3d to) {
		double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
		double h = Math.sqrt(dx * dx + dz * dz);
		float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
		float pitch = (float) -Math.toDegrees(Math.atan2(dy, h));
		return new float[]{yaw, pitch};
	}

	public static boolean typeAllowed(Entity e, boolean players, boolean mobs, boolean animals) {
		return (e instanceof PlayerEntity && players)
			|| (e instanceof Monster && mobs)
			|| (e instanceof AnimalEntity && animals);
	}

	public static LivingEntity target(double range, boolean players, boolean mobs, boolean animals, boolean lowestHealth) {
		LivingEntity best = null;
		double bestScore = Double.MAX_VALUE;
		for (Entity e : mc.world.getEntities()) {
			if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive() || le.isSpectator()) continue;
			if (!typeAllowed(le, players, mobs, animals)) continue;
			double d = mc.player.distanceTo(le);
			if (d > range) continue;
			double score = lowestHealth ? le.getHealth() : d;
			if (score < bestScore) {
				bestScore = score;
				best = le;
			}
		}
		return best;
	}

	public static Vec3d aimPoint(LivingEntity e) {
		return e.getPos().add(0, e.getHeight() * 0.6, 0);
	}

	public static void attack(Entity e) {
		mc.interactionManager.attackEntity(mc.player, e);
		mc.player.swingHand(Hand.MAIN_HAND);
	}
}
