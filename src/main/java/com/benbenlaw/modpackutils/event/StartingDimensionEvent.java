package com.benbenlaw.modpackutils.event;

import com.benbenlaw.modpackutils.ModpackUtils;
import com.benbenlaw.modpackutils.config.MUConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;

import java.util.Set;

@EventBusSubscriber(modid = ModpackUtils.MOD_ID)
public class StartingDimensionEvent {

    private static final String JOINED_TAG = "modpackutils_starting_dimension_done";

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.entityTags().contains(JOINED_TAG)) return;

        ServerLevel target = getStartingLevel(player);
        if (target == null) return;

        player.addTag(JOINED_TAG);

        if (target == player.level()) return;

        player.teleport(createTransition(player, target));
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerRespawnPositionEvent event) {
        // Only override when there is no usable bed/anchor: never set, or set but since removed
        ServerPlayer player = (ServerPlayer) event.getEntity();
        if (!event.getOriginalTeleportTransition().missingRespawnBlock()
                && player.getRespawnConfig() != null) return;

        ServerLevel target = getStartingLevel(player);
        if (target == null) return;

        event.setTeleportTransition(createTransition(player, target));
    }

    private static TeleportTransition createTransition(ServerPlayer player, ServerLevel target) {
        BlockPos spawn = target.getRespawnData().pos();
        BlockPos adjusted = player.adjustSpawnLocation(target, spawn);

        return new TeleportTransition(
                target,
                Vec3.atBottomCenterOf(adjusted),
                Vec3.ZERO,
                0.0F, 0.0F,
                Set.of(),
                TeleportTransition.DO_NOTHING
        );
    }

    private static ServerLevel getStartingLevel(ServerPlayer player) {
        String configured = MUConfig.startingDimension.get().trim();
        if (configured.isEmpty()) return null;

        Identifier id = Identifier.tryParse(configured);
        if (id == null) {
            ModpackUtils.LOGGER.warn("Invalid Starting Dimension in modpack.toml: {}", configured);
            return null;
        }

        ServerLevel level = player.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (level == null) {
            ModpackUtils.LOGGER.warn("Starting Dimension {} does not exist", configured);
        }
        return level;
    }
}
