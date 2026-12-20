package com.example.hackclient.modules;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class WorldModules {

	public static class Scaffold extends Module {
		public Scaffold() { super("Scaffold", "Places blocks under your feet", Category.WORLD); }

		@Override public void onTick() {
			if (mc.currentScreen != null) return;
			BlockPos below = mc.player.getBlockPos().down();
			if (!mc.world.getBlockState(below).isReplaceable()) return;

			int slot = -1;
			for (int i = 0; i < 9; i++) {
				if (mc.player.getInventory().getStack(i).getItem() instanceof BlockItem) { slot = i; break; }
			}
			if (slot == -1) return;

			for (Direction d : Direction.values()) {
				BlockPos n = below.offset(d);
				if (mc.world.getBlockState(n).isReplaceable()) continue;
				Direction face = d.getOpposite();
				mc.player.getInventory().selectedSlot = slot;
				Vec3d hit = Vec3d.ofCenter(n).add(Vec3d.of(face.getVector()).multiply(0.5));
				mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(hit, face, n, false));
				mc.player.swingHand(Hand.MAIN_HAND);
				return;
			}
		}
	}

	public static class Nuker extends Module {
		Setting.Num range = num("Range", 4, 1, 6, 1);

		public Nuker() { super("Nuker", "Breaks the closest blocks around you", Category.WORLD); }

		@Override public void onTick() {
			int r = range.i();
			BlockPos base = mc.player.getBlockPos();
			BlockPos best = null;
			double bestD = Double.MAX_VALUE;
			for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
				BlockPos p = base.add(x, y, z);
				BlockState s = mc.world.getBlockState(p);
				if (s.isAir() || !s.getFluidState().isEmpty() || s.getHardness(mc.world, p) < 0) continue;
				double d = p.getSquaredDistance(mc.player.getPos());
				if (d <= r * r && d < bestD) { bestD = d; best = p; }
			}
			if (best != null) {
				mc.interactionManager.updateBlockBreakingProgress(best, Direction.UP);
				mc.player.swingHand(Hand.MAIN_HAND);
			}
		}
	}
}
