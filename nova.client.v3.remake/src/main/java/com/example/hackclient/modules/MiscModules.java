package com.example.hackclient.modules;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;
import net.minecraft.util.Hand;

public final class MiscModules {

	public static class AntiAFK extends Module {
		Setting.Num interval = num("Interval (s)", 10, 2, 60, 1);
		private int ticks;

		public AntiAFK() { super("AntiAFK", "Jumps and swings periodically", Category.MISC); }

		@Override public void onTick() {
			if (++ticks >= interval.i() * 20) {
				ticks = 0;
				mc.player.swingHand(Hand.MAIN_HAND);
				if (mc.player.isOnGround()) mc.player.jump();
			}
		}
	}
}
