package com.example.hackclient.modules;

import com.example.hackclient.mixin.LivingEntityAccessor;
import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;

/** Second batch of modules. Registered in ModuleManager.init(). */
public final class MoreModules {

	// ---------------------------------------------------------------- COMBAT

	public static class AutoClicker extends Module {
		Setting.Num cps = num("CPS", 10, 1, 20, 1);
		private int timer;

		public AutoClicker() { super("AutoClicker", "Attacks repeatedly while you hold attack", Category.COMBAT); }

		@Override public void onTick() {
			if (mc.currentScreen != null || !mc.options.attackKey.isPressed()) return;
			if (++timer < Math.max(1, 20 / cps.i())) return;
			timer = 0;
			if (mc.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity le && le.isAlive()) {
				Util.attack(le);
			}
		}
	}

	public static class AutoArmor extends Module {
		private int t;

		public AutoArmor() { super("AutoArmor", "Equips armor from your inventory", Category.COMBAT); }

		@Override public void onTick() {
			if (mc.currentScreen != null || ++t < 5) return;
			t = 0;
			ScreenHandler h = mc.player.playerScreenHandler;
			for (int i = 9; i < 45; i++) {
				ItemStack st = h.getSlot(i).getStack();
				if (st.isEmpty()) continue;
				EquippableComponent eq = st.get(DataComponentTypes.EQUIPPABLE);
				if (eq == null || !eq.slot().isArmorSlot()) continue;
				if (!mc.player.getEquippedStack(eq.slot()).isEmpty()) continue;
				mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
				return;
			}
		}
	}

	// ---------------------------------------------------------------- MOVEMENT

	public static class Jesus extends Module {
		public Jesus() { super("Jesus", "Float on water", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.player.isTouchingWater() && !mc.options.sneakKey.isPressed()) {
				Vec3d v = mc.player.getVelocity();
				mc.player.setVelocity(v.x, 0.1, v.z);
			}
		}
	}

	public static class HighJump extends Module {
		Setting.Num height = num("Height", 0.8, 0.45, 2.0, 0.05);

		public HighJump() { super("HighJump", "Jump much higher", Category.MOVEMENT); }

		@Override public void onTick() {
			Vec3d v = mc.player.getVelocity();
			if (mc.options.jumpKey.isPressed() && Math.abs(v.y - 0.42) < 0.02) {
				mc.player.setVelocity(v.x, height.value, v.z);
			}
		}
	}

	public static class Sneak extends Module {
		public Sneak() { super("Sneak", "Always sneak", Category.MOVEMENT); }

		@Override public void onTick() { mc.options.sneakKey.setPressed(true); }
		@Override public void onDisable() { KeyBinding.updatePressedStates(); }
	}

	public static class AutoJump extends Module {
		public AutoJump() { super("AutoJump", "Jumps over obstacles for you", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.player.isOnGround() && mc.player.horizontalCollision && Util.moving()) mc.player.jump();
		}
	}

	public static class Jetpack extends Module {
		Setting.Num speed = num("Speed", 0.4, 0.1, 1.5, 0.05);

		public Jetpack() { super("Jetpack", "Hold jump to fly upward", Category.MOVEMENT); }

		@Override public void onTick() {
			if (mc.options.jumpKey.isPressed()) {
				Vec3d v = mc.player.getVelocity();
				mc.player.setVelocity(v.x, speed.value, v.z);
			}
		}
	}

	// ---------------------------------------------------------------- PLAYER

	public static class AutoTool extends Module {
		public AutoTool() { super("AutoTool", "Selects the fastest tool for the block you mine", Category.PLAYER); }

		@Override public void onTick() {
			if (!mc.options.attackKey.isPressed()) return;
			if (!(mc.crosshairTarget instanceof BlockHitResult b) || b.getType() != HitResult.Type.BLOCK) return;
			BlockState s = mc.world.getBlockState(b.getBlockPos());
			float best = 1f;
			int slot = -1;
			for (int i = 0; i < 9; i++) {
				float sp = mc.player.getInventory().getStack(i).getMiningSpeedMultiplier(s);
				if (sp > best) { best = sp; slot = i; }
			}
			if (slot != -1) mc.player.getInventory().selectedSlot = slot;
		}
	}

	public static class ChestStealer extends Module {
		Setting.Num delay = num("Delay (ticks)", 1, 0, 10, 1);
		private int t;

		public ChestStealer() { super("ChestStealer", "Takes everything from open chests", Category.PLAYER); }

		@Override public void onTick() {
			if (!(mc.currentScreen instanceof GenericContainerScreen gs)) return;
			if (++t <= delay.i()) return;
			t = 0;
			GenericContainerScreenHandler h = gs.getScreenHandler();
			int size = h.getRows() * 9;
			for (int i = 0; i < size; i++) {
				if (!h.getSlot(i).getStack().isEmpty()) {
					mc.interactionManager.clickSlot(h.syncId, i, 0, SlotActionType.QUICK_MOVE, mc.player);
					return;
				}
			}
		}
	}

	public static class NoJumpDelay extends Module {
		public NoJumpDelay() { super("NoJumpDelay", "Removes the delay between jumps", Category.PLAYER); }

		@Override public void onTick() {
			((LivingEntityAccessor) mc.player).hc$setJumpingCooldown(0);
		}
	}

	// ---------------------------------------------------------------- WORLD

	public static class AutoMine extends Module {
		public AutoMine() { super("AutoMine", "Holds the attack/mine button for you", Category.WORLD); }

		@Override public void onTick() { if (mc.currentScreen == null) mc.options.attackKey.setPressed(true); }
		@Override public void onDisable() { KeyBinding.updatePressedStates(); }
	}

	// ---------------------------------------------------------------- MISC

	public static class AutoLog extends Module {
		Setting.Num health = num("Health", 6, 1, 19, 1);

		public AutoLog() { super("AutoLog", "Disconnects when your health is low", Category.MISC); }

		@Override public void onTick() {
			if (mc.player.getHealth() <= health.value && mc.getNetworkHandler() != null) {
				mc.getNetworkHandler().getConnection().disconnect(Text.literal("[nova.client.v3.remake] AutoLog: low health"));
				setEnabled(false);
			}
		}
	}

	public static class Twerk extends Module {
		Setting.Num delay = num("Delay (ticks)", 2, 1, 10, 1);
		private int t;

		public Twerk() { super("Twerk", "Rapidly toggles sneak", Category.MISC); }

		@Override public void onTick() {
			t++;
			mc.options.sneakKey.setPressed((t % (delay.i() * 2)) < delay.i());
		}

		@Override public void onDisable() { KeyBinding.updatePressedStates(); }
	}

	public static class Spin extends Module {
		Setting.Num speed = num("Speed", 20, 1, 90, 1);

		public Spin() { super("Spin", "Spins your character", Category.MISC); }

		@Override public void onTick() { mc.player.setYaw(mc.player.getYaw() + speed.f()); }
	}

	// ---------------------------------------------------------------- RENDER

	public static class NoWeather extends Module {
		public NoWeather() { super("NoWeather", "Hides rain and thunder", Category.RENDER); }

		@Override public void onTick() {
			mc.world.setRainGradient(0f);
			mc.world.setThunderGradient(0f);
		}
	}

	public static class NoBob extends Module {
		private boolean old = true;

		public NoBob() { super("NoBob", "Disables view bobbing", Category.RENDER); }

		@Override public void onEnable() { old = mc.options.getBobView().getValue(); }
		@Override public void onTick() { mc.options.getBobView().setValue(false); }
		@Override public void onDisable() { mc.options.getBobView().setValue(old); }
	}

	public static class FovChanger extends Module {
		Setting.Num fov = num("FOV", 110, 30, 110, 1);
		private int old = -1;

		public FovChanger() { super("FOV", "Sets a custom field of view", Category.RENDER); }

		@Override public void onEnable() { old = mc.options.getFov().getValue(); }
		@Override public void onTick() { mc.options.getFov().setValue(fov.i()); }
		@Override public void onDisable() {
			if (old > 0) mc.options.getFov().setValue(old);
			old = -1;
		}
	}
}
