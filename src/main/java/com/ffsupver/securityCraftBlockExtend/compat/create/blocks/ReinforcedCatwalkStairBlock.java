package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.*;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;

public class ReinforcedCatwalkStairBlock extends CatwalkStairBlock implements IReinforcedBlock, EntityBlock {

    private final Block vanillaBlock;
    protected final float destroyTimeForOwner;

    public ReinforcedCatwalkStairBlock(Properties properties, Block vanillaBlock,String metal) {
        super(OwnableBlock.withReinforcedDestroyTime(properties),metal);
        this.vanillaBlock = vanillaBlock;
        this.destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return BlockUtils.getDestroyProgress(super::getDestroyProgress, destroyTimeForOwner, state, player, level, pos);
    }

    @Override
    public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
        return ConfigHandler.SERVER.alwaysDrop.get() || super.canHarvestBlock(state, level, pos, player);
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
        BlockPos pos = context.getClickedPos();
        Vec3 subbox = context.getClickLocation().subtract(pos.getCenter());
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!(Boolean)state.getValue(RAILING_RIGHT) && !(Boolean)state.getValue(RAILING_LEFT)) {
            level.removeBlock(pos, false);
            if (!player.getAbilities().instabuild) {
                player.addItem(new ItemStack(state.getBlock().asItem()));
            }

            IWrenchable.playRemoveSound(level, pos);
            return InteractionResult.SUCCESS;
        } else {
            double xPos = subbox.x;
            double zPos = subbox.z;
            Direction dir = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            boolean left = false;
            if (dir == Direction.NORTH) {
                left = xPos > (double)0.0F;
            }

            if (dir == Direction.SOUTH) {
                left = xPos < (double)0.0F;
            }

            if (dir == Direction.EAST) {
                left = zPos > (double)0.0F;
            }

            if (dir == Direction.WEST) {
                left = zPos < (double)0.0F;
            }

            if (!level.isClientSide() && state.getValue(left ? RAILING_LEFT : RAILING_RIGHT)) {
                level.setBlock(pos, state.setValue(left ? RAILING_LEFT : RAILING_RIGHT, false), 3);
                if (!player.getAbilities().instabuild) {
                    player.addItem(new ItemStack(CreateDecoReinforcedBlocks.findRailingForStairs(state.getBlock())));
                }

                IWrenchable.playRemoveSound(level, pos);
                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.PASS;
            }
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnableBlockEntity(pos, state);
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock;
    }
}