package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock;

import blusunrize.immersiveengineering.api.wires.IImmersiveConnectable;
import blusunrize.immersiveengineering.common.blocks.metal.BasicConnectorBlock;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.withReinforcedDestroyTime;

public class ReinforcedConnectorBlock<T  extends BlockEntity&IImmersiveConnectable> extends BasicConnectorBlock<T> implements IReinforcedBlock {
    protected final float destroyTimeForOwner;
    private final Supplier<Block> vanillaBlock;
    public ReinforcedConnectorBlock(Properties props, RegistryObject<BlockEntityType<T>> type, Supplier<Block> vanillaBlock) {
        super(withReinforcedDestroyTime(props), type);
        this.vanillaBlock = vanillaBlock;

        destroyTimeForOwner = getStoredDestroyTime();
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

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock.get();
    }
}
