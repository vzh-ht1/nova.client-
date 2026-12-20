package com.example.hackclient.modules;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;

public final class CombatModules {

	public static class KillAura extends Module {
		Setting.Num range = num("Range", 4.2, 1, 6, 0.1);
		Setting.Bool rotate = bool("Rotate", true);
		Setting.Bool players = bool("Players", true);
		Setting.Bool mobs = bool("Mobs", true);
		Setting.Bool animals = bool("Animals", false);
		Setting.Bool cooldown = bool("Cooldown", true);
		Setting.Mode priority = mode("Priority", "Closest", "Lowest Health");

		public KillAura() { super("KillAura", "Attacks nearby entities automatically", Category.COMBAT); }

		@Override public void onTick() {
			LivingEntity t = Util.target(range.value, players.value, mobs.value, animals.value, priority.is("Lowest Health"));
			if (t == null) return;
			if (rotate.value) {
				float[] r = Util.rotations(mc.player.getEyePos(), Util.aimPoint(t));
				mc.player.setYaw(r[0]);
				mc.player.setPitch(r[1]);
			}
			if (!cooldown.value || mc.player.getAttackCooldownProgress(0.5f) >= 1f) Util.attack(t);
		}
	}

	public static class TriggerBot extends Module {
		Setting.Bool cooldown = bool("Cooldown", true);
		Setting.Bool players = bool("Players", true);
		Setting.Bool mobs = bool("Mobs", true);
		Setting.Bool animals = bool("Animals", false);

		public TriggerBot() { super("TriggerBot", "Attacks whatever your crosshair is on", Category.COMBAT); }

		@Override public void onTick() {
			if (mc.currentScreen != null) return;
			if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le
				&& le.isAlive() && Util.typeAllowed(le, players.value, mobs.value, animals.value)) {
				if (!cooldown.value || mc.player.getAttackCooldownProgress(0.5f) >= 1f) Util.attack(le);
			}
		}
	}

	public static class AimAssist extends Module {
		Setting.Num range = num("Range", 5, 1, 8, 0.5);
		Setting.Num smooth = num("Smoothing", 0.15, 0.02, 1, 0.01);
		Setting.Bool players = bool("Players", true);
		Setting.Bool mobs = bool("Mobs", true);
		Setting.Bool animals = bool("Animals", false);

		public AimAssist() { super("AimAssist", "Smoothly pulls your aim toward targets", Category.COMBAT); }

		@Override public void onTick() {
			if (mc.currentScreen != null) return;
			LivingEntity t = Util.target(range.value, players.value, mobs.value, animals.value, false);
			if (t == null) return;
			float[] r = Util.rotations(mc.player.getEyePos(), Util.aimPoint(t));
			float s = smooth.f();
			mc.player.setYaw(mc.player.getYaw() + MathHelper.wrapDegrees(r[0] - mc.player.getYaw()) * s);
			mc.player.setPitch(mc.player.getPitch() + (r[1] - mc.player.getPitch()) * s);
		}
	}

	public static class AutoTotem extends Module {
		Setting.Num health = num("Health", 20, 1, 20, 1);

		public AutoTotem() { super("AutoTotem", "Keeps a Totem of Undying in your offhand", Category.COMBAT); }

		@Override public void onTick() {
			if (mc.currentScreen != null) return;
			if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
			if (mc.player.getHealth() > health.value) return;
			for (int i = 0; i < 36; i++) {
				if (mc.player.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) {
					int slot = i < 9 ? 36 + i : i;
					mc.interactionManager.clickSlot(mc.player.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, mc.player);
					return;
				}
			}
		}
	}

	/** Logic lives in ClientPlayNetworkHandlerMixin. */
	public static class Velocity extends Module {
		public Velocity() { super("Velocity", "Ignores knockback", Category.COMBAT); }
	}
}
