package com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedGantryShaft;

import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;

import static com.ffsupver.securityCraftBlockExtend.util.OwnerUtil.canInteract;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.withReinforcedDestroyTime;

public class ReinforcedGantryCarriageBlock extends GantryCarriageBlock implements IReinforcedBlock {
    protected final float destroyTimeForOwner;
    public ReinforcedGantryCarriageBlock(Properties properties) {
        super(withReinforcedDestroyTime(properties));
        destroyTimeForOwner = getStoredDestroyTime();
    }


    @Override
    public Block getVanillaBlock() {
        return AllBlocks.GANTRY_CARRIAGE.get();
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player player)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(worldIn, pos, player));
        super.setPlacedBy(worldIn, pos, state, placer, stack);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return BlockUtils.getDestroyProgress(super::getDestroyProgress, destroyTimeForOwner, state, player, level, pos);
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        if (!canBeWrenched(context)){
            return InteractionResult.PASS;
        }
        return super.onWrenched(state, context);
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

    @Override
    public BlockEntityType<? extends GantryCarriageBlockEntity> getBlockEntityType() {
        return CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE_ENTITY.get();
    }
}
