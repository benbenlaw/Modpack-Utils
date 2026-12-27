package com.benbenlaw.modpackutils.mixin;

import com.benbenlaw.modpackutils.config.MUConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Redirect(method = "tickThunder", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextDouble()D"))
    private double benbenlaw$disableSkeletonTrap(RandomSource random) {
        return MUConfig.disableSkeletonHorseTrap.get() ? 1.0 : random.nextDouble();
    }
}
