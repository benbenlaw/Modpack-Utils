package com.benbenlaw.modpackutils.event;

import com.benbenlaw.modpackutils.ModpackUtils;
import com.benbenlaw.modpackutils.util.MUTags;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = ModpackUtils.MOD_ID)
public class IronGolemEvent {

    private static BlockPattern ironGolemFull;

    private static BlockPattern getPattern() {
        if (ironGolemFull == null) {
            ironGolemFull = BlockPatternBuilder.start()
                    .aisle("~^~", "###", "~#~")
                    .where('^', BlockInWorld.hasState(state -> state.is(MUTags.Blocks.IRON_GOLEM_HEAD_BLOCKS)))
                    .where('#', BlockInWorld.hasState(state -> state.is(MUTags.Blocks.IRON_GOLEM_BODY_BLOCKS)))
                    .where('~', BlockInWorld.hasState(BlockBehaviour.BlockStateBase::isAir))
                    .build();
        }
        return ironGolemFull;
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!event.getPlacedBlock().is(MUTags.Blocks.IRON_GOLEM_HEAD_BLOCKS)) return;

        BlockPattern.BlockPatternMatch match = getPattern().find(level, event.getPos());
        if (match == null) return;

        IronGolem golem = EntityTypes.IRON_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
        if (golem == null) return;
        golem.setPlayerCreated(true);

        for (int w = 0; w < getPattern().getWidth(); w++) {
            for (int h = 0; h < getPattern().getHeight(); h++) {
                BlockInWorld block = match.getBlock(w, h, 0);
                level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
                level.levelEvent(2001, block.getPos(), Block.getId(block.getState()));
            }
        }

        BlockPos spawnPos = match.getBlock(1, 2, 0).getPos();
        golem.setPos(spawnPos.getX() + 0.5, spawnPos.getY() + 0.05, spawnPos.getZ() + 0.5);
        level.addFreshEntity(golem);

        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(player, golem);
        }

        for (int w = 0; w < getPattern().getWidth(); w++) {
            for (int h = 0; h < getPattern().getHeight(); h++) {
                level.updateNeighborsAt(match.getBlock(w, h, 0).getPos(), Blocks.AIR);
            }
        }
    }
}
