package com.benbenlaw.modpackutils.mixin.client;

import com.benbenlaw.modpackutils.config.MUConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SkyRenderer.class)
public class HorizonHeightMixin {

    // The lower sky goes dark below this height, vanilla uses the bottom of the world
    @Inject(method = "isBelowMinY", at = @At("HEAD"), cancellable = true)
    private void benbenlaw$useHorizonHeight(float deltaPartialTick, ClientLevel level, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(Minecraft.getInstance().player.getEyePosition(deltaPartialTick).y < MUConfig.horizonHeight.get());
    }
}
