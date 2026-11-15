package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.items.RailingBlockItem;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;

public class ReinforcedRailingBlockItem extends RailingBlockItem {

    public ReinforcedRailingBlockItem(CatwalkRailingBlock block, Item.Properties props) {
        super(block, props);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        BlockState state = ctx.getLevel().getBlockState(ctx.getClickedPos());

        if (state.getBlock() instanceof ReinforcedCatwalkStairBlock stair) {
            return tryAttachRailing(ctx, stair);
        }

        return super.useOn(ctx);
    }

    private InteractionResult tryAttachRailing(UseOnContext ctx, ReinforcedCatwalkStairBlock stair) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = ctx.getPlayer();
        if (player == null) return InteractionResult.PASS;

        // 1) 仅当手上是本楼梯对应的强化栏杆时才处理
        Block expectedRailing;
        try {
            expectedRailing = CreateDecoReinforcedBlocks.findRailingForStairs(stair);
        } catch (IllegalStateException e) {
            return InteractionResult.PASS;
        }
        if (expectedRailing != this.getBlock()) {
            // 拿的是别的材质，退回父类的普通放置流程
            return super.useOn(ctx);
        }

        // 2) 强化方块：修改状态前校验所有权
        if (!isOwner(level, pos, player)) {
            return InteractionResult.FAIL;
        }

        // 3) 计算加在左/右侧（与原版算法完全一致）
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        double xPos = ctx.getClickLocation().x - pos.getX() - 0.5D;
        double zPos = ctx.getClickLocation().z - pos.getZ() - 0.5D;
        boolean left = false;
        if (facing == Direction.NORTH) left = xPos > 0;
        if (facing == Direction.SOUTH) left = xPos < 0;
        if (facing == Direction.EAST)  left = zPos > 0;
        if (facing == Direction.WEST)  left = zPos < 0;

        if (state.getValue(left ? CatwalkStairBlock.RAILING_LEFT : CatwalkStairBlock.RAILING_RIGHT)) {
            return InteractionResult.PASS; // 该侧已有栏杆
        }

        // 4) 应用 & 播放 & 事件（照搬原版）
        SoundType soundType = state.getSoundType();
        level.setBlock(pos,
                state.setValue(left ? CatwalkStairBlock.RAILING_LEFT
                        : CatwalkStairBlock.RAILING_RIGHT, true), 3);
        level.playSound(player, pos, this.getPlaceSound(state), SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));

        if (!player.getAbilities().instabuild) {
            ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isOwner(Level level, BlockPos pos, Player player) {
        if (level.getBlockEntity(pos) instanceof IOwnable ownable) {
            Owner owner = ownable.getOwner();
            return owner != null && owner.isTreatedTheSameAs(new Owner(player));
        }
        return false;
    }
}
