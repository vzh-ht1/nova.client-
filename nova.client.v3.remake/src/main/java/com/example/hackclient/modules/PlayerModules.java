package com.example.hackclient.modules;

import com.example.hackclient.mixin.ClientPlayerInteractionManagerAccessor;
import com.example.hackclient.mixin.MinecraftClientAccessor;
import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;

public final class PlayerModules {

	public static class FastPlace extends Module {
		Setting.Num delay = num("Delay", 0, 0, 3, 1);

		public FastPlace() { super("FastPlace", "Removes the block placement delay", Category.PLAYER); }

		@Override public void onTick() {
			((MinecraftClientAccessor) mc).hc$setItemUseCooldown(Math.min(delay.i(), 3));
		}
	}

	public static class FastBreak extends Module {
		public FastBreak() { super("FastBreak", "Removes the delay between block breaks", Category.PLAYER); }

		@Override public void onTick() {
			if (mc.interactionManager != null)
				((ClientPlayerInteractionManagerAccessor) mc.interactionManager).hc$setBlockBreakingCooldown(0);
		}
	}

	public static class AutoRespawn extends Module {
		public AutoRespawn() { super("AutoRespawn", "Respawns instantly when you die", Category.PLAYER); }

		@Override public void onTick() {
			if (mc.currentScreen instanceof DeathScreen) mc.player.requestRespawn();
		}
	}

	public static class AutoEat extends Module {
		Setting.Num hunger = num("Hunger", 14, 1, 19, 1);
		private boolean eating;

		public AutoEat() { super("AutoEat", "Eats food from your hotbar when hungry", Category.PLAYER); }

		@Override public void onTick() {
			int slot = -1;
			if (mc.currentScreen == null && mc.player.getHungerManager().getFoodLevel() <= hunger.value) {
				for (int i = 0; i < 9; i++) {
					if (mc.player.getInventory().getStack(i).contains(DataComponentTypes.FOOD)) { slot = i; break; }
				}
			}
			if (slot != -1) {
				mc.player.getInventory().selectedSlot = slot;
				mc.options.useKey.setPressed(true);
				eating = true;
			} else if (eating) {
				eating = false;
				KeyBinding.updatePressedStates();
			}
		}

		@Override public void onDisable() {
			if (eating) KeyBinding.updatePressedStates();
			eating = false;
		}
	}
}
