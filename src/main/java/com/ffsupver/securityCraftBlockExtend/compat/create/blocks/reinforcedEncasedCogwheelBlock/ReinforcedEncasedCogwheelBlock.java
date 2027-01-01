package com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedCogwheelBlock;

import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;

import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.REINFORCED_ENCASED_COGWHEEL_ENTITY;
import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.REINFORCED_ENCASED_LARGE_COGWHEEL_ENTITY;
import static com.ffsupver.securityCraftBlockExtend.util.OwnerUtil.canInteract;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.withReinforcedDestroyTime;

public class ReinforcedEncasedCogwheelBlock extends EncasedCogwheelBlock implements IReinforcedBlock {

    protected final float destroyTimeForOwner;
    protected final Block vanillaBlock;

    public ReinforcedEncasedCogwheelBlock(Properties properties, Supplier<Block> casing, Block vanillaBlock, boolean large) {
        super(withReinforcedDestroyTime(properties), large, casing);
        this.vanillaBlock = vanillaBlock;
        this.destroyTimeForOwner = getStoredDestroyTime();
    }

    @Override
    public BlockEntityType<? extends SimpleKineticBlockEntity> getBlockEntityType() {
        return (isLarge ? REINFORCED_ENCASED_LARGE_COGWHEEL_ENTITY : REINFORCED_ENCASED_COGWHEEL_ENTITY).get();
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
        if (!canBeWrenched(context)) {
            return InteractionResult.PASS;
        }
        return super.onWrenched(state, context);
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (!canBeWrenched(context)) {
            return InteractionResult.PASS;
        }
        return super.onSneakWrenched(state, context);
    }

    private boolean canBeWrenched(UseOnContext context) {
        return canInteract(context.getLevel(), context.getClickedPos(), context.getPlayer());
    }

    @Override
    public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem, Player player, InteractionHand hand, BlockHitResult ray) {
        super.handleEncasing(state, level, pos, heldItem, player, hand, ray);
        if (player != null)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock;
    }

    @Override
    public ItemRequirement getRequiredItems(BlockState state, BlockEntity be) {
        return ItemRequirement.INVALID;
    }
}