package com.example.hackclient.modules;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.module.ModuleManager;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public final class RenderModules {

	public static class Fullbright extends Module {
		public Fullbright() { super("Fullbright", "See in the dark", Category.RENDER); }

		@Override public void onTick() {
			mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 1000, 0, false, false, false));
		}

		@Override public void onDisable() {
			if (mc.player != null) mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
		}
	}

	/** Glow outline; the actual override is in EntityMixin. */
	public static class ESP extends Module {
		static Setting.Num range;
		static Setting.Bool players, mobs, animals, items;

		public ESP() {
			super("ESP", "Outlines entities through walls", Category.RENDER);
			range = num("Range", 64, 8, 128, 8);
			players = bool("Players", true);
			mobs = bool("Mobs", true);
			animals = bool("Animals", false);
			items = bool("Items", true);
		}

		public static boolean shouldGlow(Entity e) {
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc.player == null || e == mc.player || !e.getWorld().isClient()) return false;
			if (!ModuleManager.isActive("ESP")) return false;
			if (e instanceof ItemEntity) return items.value && mc.player.distanceTo(e) <= range.value;
			if (!(e instanceof LivingEntity)) return false;
			if (!Util.typeAllowed(e, players.value, mobs.value, animals.value)) return false;
			return mc.player.distanceTo(e) <= range.value;
		}
	}

	public static class TimeChanger extends Module {
		Setting.Num time = num("Time", 6000, 0, 24000, 500);

		public TimeChanger() { super("TimeChanger", "Client-side time of day", Category.RENDER); }

		@Override public void onTick() {
			mc.world.getLevelProperties().setTimeOfDay(time.i());
		}
	}

	public static class Zoom extends Module {
		Setting.Num fov = num("FOV", 30, 10, 90, 5);
		private int old = -1;

		public Zoom() { super("Zoom", "Lowers your field of view", Category.RENDER); }

		@Override public void onEnable() {
			old = mc.options.getFov().getValue();
		}

		@Override public void onTick() {
			mc.options.getFov().setValue(Math.max(30, fov.i()));
		}

		@Override public void onDisable() {
			if (old > 0) mc.options.getFov().setValue(old);
			old = -1;
		}
	}
}
