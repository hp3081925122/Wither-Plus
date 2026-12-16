package com.witherplus.item;

import com.witherplus.SpecialSummonTracker;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SpecialSkullItem extends StandingAndWallBlockItem {
    public SpecialSkullItem(Properties properties) {
        super(Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL, Direction.DOWN, properties);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        boolean placed = super.placeBlock(context, state);
        // 地面与墙面放置统一在方块放置后立即写入特殊标记，确保在 WitherSkullBlock.checkSpawn 之前生效
        if (placed) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            if (level.getBlockEntity(pos) instanceof SkullBlockEntity skull) {
                skull.getPersistentData().putBoolean(SpecialSummonTracker.SKULL_TAG, true);
                skull.setChanged();
                if (!level.isClientSide()) {
                    level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
                }
            }
        }
        return placed;
    }

    @Override
    public void registerBlocks(Map<Block, Item> map, Item item) {
    }
}
