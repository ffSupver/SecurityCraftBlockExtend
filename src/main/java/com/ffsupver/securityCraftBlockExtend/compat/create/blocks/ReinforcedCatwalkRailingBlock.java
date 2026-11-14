package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.*;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import org.jetbrains.annotations.Nullable;

public class ReinforcedCatwalkRailingBlock extends CatwalkRailingBlock implements IReinforcedBlock, EntityBlock {

    private final Block vanillaBlock;
    protected final float destroyTimeForOwner;

    public ReinforcedCatwalkRailingBlock(BlockBehaviour.Properties properties, Block vanillaBlock) {
        super(OwnableBlock.withReinforcedDestroyTime(properties));
        this.vanillaBlock = vanillaBlock;
        this.destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return BlockUtils.getDestroyProgress(super::getDestroyProgress, destroyTimeForOwner, state, player, level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player player)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));

        if (stack.hasCustomHoverName() && level.getBlockEntity(pos) instanceof INameSetter nameable)
            nameable.setCustomName(stack.getHoverName());
    }

    private boolean canInteract(Level level,BlockPos pos,Player player){
        Owner owner = null;
        if (level.getBlockEntity(pos) instanceof IOwnable iOwnable){
            owner = iOwnable.getOwner();
        }
        return owner != null && owner.isTreatedTheSameAs(new Owner(player));
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (!canInteract(context.getLevel(), context.getClickedPos(), context.getPlayer())){
            return InteractionResult.SUCCESS;
        }
        return super.onSneakWrenched(state, context);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return ConfigHandler.SERVER.alwaysDrop.get() || super.canHarvestBlock(state, level, pos, player);
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnableBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }
}
