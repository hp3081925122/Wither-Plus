package com.witherplus.item;

import com.witherplus.SpecialSummonTracker;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class SpecialSkullItem extends StandingAndWallBlockItem {
    public SpecialSkullItem(Properties properties) {
        super(Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL, Direction.DOWN, properties);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        boolean updated = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        // 地面与墙面放置统一在此写入特殊标记，确保在 WitherSkullBlock.checkSpawn 之前生效
        if (level.getBlockEntity(pos) instanceof SkullBlockEntity skull) {
            skull.getPersistentData().putBoolean(SpecialSummonTracker.SKULL_TAG, true);
            skull.setChanged();
            if (!level.isClientSide()) {
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
            return true;
        }
        return updated;
    }

    @Override
    public void registerBlocks(Map<Block, Item> map, Item item) {
    }
}
