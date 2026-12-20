package com.example.hackclient.mixin;

import com.example.hackclient.module.ModuleManager;
import com.example.hackclient.modules.RenderModules;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/** ESP module: force the vanilla glow outline on selected entities (client-side only). */
	@Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
	private void hc$glow(CallbackInfoReturnable<Boolean> cir) {
		if (ModuleManager.ready() && RenderModules.ESP.shouldGlow((Entity) (Object) this)) {
			cir.setReturnValue(true);
		}
	}
}
