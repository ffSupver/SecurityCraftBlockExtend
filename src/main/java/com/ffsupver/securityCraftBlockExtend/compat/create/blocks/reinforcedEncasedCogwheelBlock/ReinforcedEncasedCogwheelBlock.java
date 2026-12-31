package com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedCogwheelBlock;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.encasing.EncasedBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.data.Iterate;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.MinecraftForge;

import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.REINFORCED_ENCASED_COGWHEEL_ENTITY;
import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.REINFORCED_ENCASED_LARGE_COGWHEEL_ENTITY;
import static com.ffsupver.securityCraftBlockExtend.util.OwnerUtil.canInteract;
import static com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock.BOTTOM_SHAFT;
import static com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock.TOP_SHAFT;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.getStoredDestroyTime;
import static net.geforcemods.securitycraft.blocks.OwnableBlock.withReinforcedDestroyTime;

public class ReinforcedEncasedCogwheelBlock extends RotatedPillarKineticBlock implements EncasedBlock, ICogWheel, IBE<ReinforcedEncasedCogwheelBlockEntity>, IReinforcedBlock {
    protected final float destroyTimeForOwner;
    protected final Block vanillaBlock;
    private final Supplier<Block> casing;
    protected final boolean isLarge;
    public ReinforcedEncasedCogwheelBlock(Properties properties, Supplier<Block> casing,Block vanillaBlock, boolean large) {
        super(withReinforcedDestroyTime(properties));
        this.casing = casing;
        this.vanillaBlock = vanillaBlock;
        isLarge = large;
        destroyTimeForOwner = getStoredDestroyTime();
        registerDefaultState(defaultBlockState().setValue(TOP_SHAFT, false)
                .setValue(BOTTOM_SHAFT, false));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(TOP_SHAFT, BOTTOM_SHAFT));
    }
    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter world, BlockPos pos, Player player) {
        if (target instanceof BlockHitResult)
            return ((BlockHitResult) target).getDirection()
                    .getAxis() != getRotationAxis(state)
                    ? isLarge ? AllBlocks.LARGE_COGWHEEL.asStack() : AllBlocks.COGWHEEL.asStack()
                    : getCasing().asItem().getDefaultInstance();
        return super.getCloneItemStack(state, target, world, pos, player);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(AXIS);
    }
    public BlockState swapShafts(BlockState state) {
        boolean bottom = state.getValue(BOTTOM_SHAFT);
        boolean top = state.getValue(TOP_SHAFT);
        state = state.setValue(BOTTOM_SHAFT, top);
        state = state.setValue(TOP_SHAFT, bottom);
        return state;
    }
    public BlockState swapShaftsForRotation(BlockState state, Rotation rotation, Direction.Axis rotationAxis) {
        if (rotation == Rotation.NONE) {
            return state;
        }

        Direction.Axis axis = state.getValue(AXIS);
        if (axis == rotationAxis) {
            return state;
        }

        if (rotation == Rotation.CLOCKWISE_180) {
            return swapShafts(state);
        }

        boolean clockwise = rotation == Rotation.CLOCKWISE_90;

        if (rotationAxis == Direction.Axis.X) {
            if (axis == Direction.Axis.Z && !clockwise
                    || axis == Direction.Axis.Y && clockwise) {
                return swapShafts(state);
            }
        } else if (rotationAxis == Direction.Axis.Y) {
            if (axis == Direction.Axis.X && !clockwise
                    || axis == Direction.Axis.Z && clockwise) {
                return swapShafts(state);
            }
        } else if (rotationAxis == Direction.Axis.Z) {
            if (axis == Direction.Axis.Y && !clockwise
                    || axis == Direction.Axis.X && clockwise) {
                return swapShafts(state);
            }
        }

        return state;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(AXIS)
                && state.getValue(face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? TOP_SHAFT : BOTTOM_SHAFT);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        Direction.Axis axis = state.getValue(AXIS);
        if (axis == Direction.Axis.X && mirror == Mirror.FRONT_BACK
                || axis == Direction.Axis.Z && mirror == Mirror.LEFT_RIGHT) {
            return swapShafts(state);
        }
        return state;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        state = swapShaftsForRotation(state, rotation, Direction.Axis.Y);
        return super.rotate(state, rotation);
    }

    @Override
    public boolean isLargeCog() {
        return isLarge;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState placedOn = context.getLevel()
                .getBlockState(context.getClickedPos()
                        .relative(context.getClickedFace()
                                .getOpposite()));
        BlockState stateForPlacement = super.getStateForPlacement(context);
        if (ICogWheel.isSmallCog(placedOn))
            stateForPlacement =
                    stateForPlacement.setValue(AXIS, ((IRotate) placedOn.getBlock()).getRotationAxis(placedOn));
        return stateForPlacement;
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
        if (context.getClickedFace()
                .getAxis() != state.getValue(AXIS))
            return super.onWrenched(state, context);

        Level level = context.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;

        BlockPos pos = context.getClickedPos();
        KineticBlockEntity.switchToBlockState(level, pos, state.cycle(context.getClickedFace()
                .getAxisDirection() == Direction.AxisDirection.POSITIVE ? TOP_SHAFT : BOTTOM_SHAFT));
        IWrenchable.playRotateSound(level, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (!canBeWrenched(context)){
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide)
            return InteractionResult.SUCCESS;
        context.getLevel()
                .levelEvent(2001, context.getClickedPos(), Block.getId(state));
        KineticBlockEntity.switchToBlockState(context.getLevel(), context.getClickedPos(),
                (isLarge ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL).getDefaultState()
                        .setValue(AXIS, state.getValue(AXIS)));
        return InteractionResult.SUCCESS;
    }

    private boolean canBeWrenched(UseOnContext context){
        return canInteract(context.getLevel(),context.getClickedPos(),context.getPlayer());
    }

    @Override
    protected boolean areStatesKineticallyEquivalent(BlockState oldState, BlockState newState) {
        if (newState.getBlock() instanceof ReinforcedEncasedCogwheelBlock
                && oldState.getBlock() instanceof ReinforcedEncasedCogwheelBlock) {
            if (newState.getValue(TOP_SHAFT) != oldState.getValue(TOP_SHAFT))
                return false;
            if (newState.getValue(BOTTOM_SHAFT) != oldState.getValue(BOTTOM_SHAFT))
                return false;
        }
        return super.areStatesKineticallyEquivalent(oldState, newState);
    }
    @Override
    public Block getCasing() {
        return casing.get();
    }

    @Override
    public void handleEncasing(BlockState state, Level level, BlockPos pos, ItemStack heldItem, Player player, InteractionHand hand, BlockHitResult ray) {
        BlockState encasedState = defaultBlockState()
                .setValue(AXIS, state.getValue(AXIS));

        for (Direction d : Iterate.directionsInAxis(state.getValue(AXIS))) {
            BlockState adjacentState = level.getBlockState(pos.relative(d));
            if (!(adjacentState.getBlock() instanceof IRotate def))
                continue;
            if (!def.hasShaftTowards(level, pos.relative(d), adjacentState, d.getOpposite()))
                continue;
            encasedState =
                    encasedState.cycle(d.getAxisDirection() == Direction.AxisDirection.POSITIVE ? TOP_SHAFT
                            : BOTTOM_SHAFT);
        }

        KineticBlockEntity.switchToBlockState(level, pos, encasedState);

        if (player != null)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
    }

    @Override
    public Class<ReinforcedEncasedCogwheelBlockEntity> getBlockEntityClass() {
        return ReinforcedEncasedCogwheelBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ReinforcedEncasedCogwheelBlockEntity> getBlockEntityType() {
        return (isLarge ? REINFORCED_ENCASED_LARGE_COGWHEEL_ENTITY : REINFORCED_ENCASED_COGWHEEL_ENTITY).get();
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock;
    }
}
