package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.simibubi.create.content.decoration.encasing.CasingBlock;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;

import static com.ffsupver.securityCraftBlockExtend.util.OwnerUtil.canInteract;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.withReinforcedDestroyTime;

public class ReinforcedCasingBlock extends CasingBlock implements IReinforcedBlock, EntityBlock {
    protected final float destroyTimeForOwner;
    protected final Block vanillaBlock;
    public ReinforcedCasingBlock(Properties p, Block vanillaBlock) {
        super(withReinforcedDestroyTime(p));
        this.vanillaBlock = vanillaBlock;
        destroyTimeForOwner = getStoredDestroyTime();
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock;
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return BlockUtils.getDestroyProgress(super::getDestroyProgress, destroyTimeForOwner, state, player, level, pos);
    }
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnableBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player player)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(worldIn, pos, player));
        super.setPlacedBy(worldIn, pos, state, placer, stack);
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (!canBeWrenched(context)){
            return InteractionResult.PASS;
        }
        return super.onSneakWrenched(state, context);
    }

    private boolean canBeWrenched(UseOnContext context){
        return canInteract(context.getLevel(),context.getClickedPos(),context.getPlayer());
    }
}
