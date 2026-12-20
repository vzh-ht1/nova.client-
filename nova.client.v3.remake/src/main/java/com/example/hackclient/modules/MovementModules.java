package com.example.hackclient.modules;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

public final class MovementModules {

	public static class Sprint extends Module {
		Setting.Bool omni = bool("Omnidirectional", false);

		public Sprint() { super("Sprint", "Always sprint", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.player.isSneaking() || mc.player.horizontalCollision) return;
			if (mc.player.getHungerManager().getFoodLevel() <= 6) return;
			boolean go = omni.value ? Util.moving() : mc.options.forwardKey.isPressed();
			if (go) mc.player.setSprinting(true);
		}
	}

	public static class Fly extends Module {
		Setting.Mode mode = mode("Mode", "Velocity", "Creative");
		Setting.Num speed = num("Speed", 1.0, 0.1, 5, 0.1);

		public Fly() { super("Fly", "Fly like in creative", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mode.is("Creative")) {
				mc.player.getAbilities().allowFlying = true;
				mc.player.getAbilities().flying = true;
				mc.player.getAbilities().setFlySpeed(speed.f() * 0.05f);
				return;
			}
			Util.setHSpeed(speed.value);
			double vy = mc.options.jumpKey.isPressed() ? speed.value : mc.options.sneakKey.isPressed() ? -speed.value : 0;
			Vec3d v = mc.player.getVelocity();
			mc.player.setVelocity(v.x, vy, v.z);
			mc.player.fallDistance = 0;
		}

		@Override public void onDisable() {
			if (mc.player == null) return;
			if (!mc.player.isCreative() && !mc.player.isSpectator()) {
				mc.player.getAbilities().allowFlying = false;
				mc.player.getAbilities().flying = false;
			}
			mc.player.getAbilities().setFlySpeed(0.05f);
		}
	}

	public static class Speed extends Module {
		Setting.Num speed = num("Speed", 0.35, 0.1, 2, 0.01);

		public Speed() { super("Speed", "Move faster on the ground and in air", Category.MOVEMENT); }

		@Override public void onTick() {
			if (Util.moving()) Util.setHSpeed(speed.value);
		}
	}

	public static class BHop extends Module {
		Setting.Num speed = num("Air Speed", 0.35, 0.1, 2, 0.01);

		public BHop() { super("BHop", "Automatically bunny-hops while moving", Category.MOVEMENT); }

		@Override public void onTick() {
			if (!Util.moving()) return;
			if (mc.player.isOnGround()) mc.player.jump();
			else Util.setHSpeed(speed.value);
		}
	}

	public static class Step extends Module {
		Setting.Num height = num("Height", 1.5, 1, 2.5, 0.5);

		public Step() { super("Step", "Walk up blocks without jumping", Category.MOVEMENT); }

		@Override public void onTick() {
			EntityAttributeInstance a = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
			if (a != null) a.setBaseValue(height.value);
		}

		@Override public void onDisable() {
			if (mc.player == null) return;
			EntityAttributeInstance a = mc.player.getAttributeInstance(EntityAttributes.STEP_HEIGHT);
			if (a != null) a.setBaseValue(0.6);
		}
	}

	public static class NoFall extends Module {
		public NoFall() { super("NoFall", "Cancels fall damage", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.player.fallDistance > 2f && mc.getNetworkHandler() != null) {
				mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, mc.player.horizontalCollision));
			}
		}
	}

	public static class Spider extends Module {
		Setting.Num speed = num("Speed", 0.2, 0.05, 0.6, 0.01);

		public Spider() { super("Spider", "Climb walls", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.player.horizontalCollision) {
				Vec3d v = mc.player.getVelocity();
				mc.player.setVelocity(v.x, speed.value, v.z);
			}
		}
	}

	public static class Glide extends Module {
		Setting.Num fall = num("Fall Speed", 0.05, 0.01, 0.3, 0.01);

		public Glide() { super("Glide", "Slows your fall", Category.MOVEMENT); }

		@Override public void onTick() {
			Vec3d v = mc.player.getVelocity();
			if (!mc.player.isOnGround() && !mc.player.isTouchingWater() && v.y < -fall.value) {
				mc.player.setVelocity(v.x, -fall.value, v.z);
			}
		}
	}

	public static class AutoWalk extends Module {
		public AutoWalk() { super("AutoWalk", "Holds the forward key for you", Category.MOVEMENT); }

		@Override public void onTick() { mc.options.forwardKey.setPressed(true); }
		@Override public void onDisable() { KeyBinding.updatePressedStates(); }
	}
}
