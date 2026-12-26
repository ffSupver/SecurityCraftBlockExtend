package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock;

import blusunrize.immersiveengineering.common.blocks.IEEntityBlock;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blocks.reinforced.BaseReinforcedBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;

public class ReinforcedCapacitorBlock extends IEEntityBlock<ReinforcedCapacitorBlockEntity> implements IReinforcedBlock {
    private final Supplier<Block> vanillaBlock;
    protected final float destroyTimeForOwner;

    public ReinforcedCapacitorBlock(Supplier<Block> vanillaBlock, RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> tileType, Properties blockProps) {
        super(tileType, BaseReinforcedBlock.withReinforcedDestroyTime(blockProps));
        this.vanillaBlock = vanillaBlock;

        destroyTimeForOwner = getStoredDestroyTime();
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock.get();
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return BlockUtils.getDestroyProgress(super::getDestroyProgress, destroyTimeForOwner, state, player, level, pos);
    }

    @Override
    public void setPlacedBy(Level worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player player)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(worldIn, pos, player));
        super.setPlacedBy(worldIn, pos, state, placer, stack);
    }
}
