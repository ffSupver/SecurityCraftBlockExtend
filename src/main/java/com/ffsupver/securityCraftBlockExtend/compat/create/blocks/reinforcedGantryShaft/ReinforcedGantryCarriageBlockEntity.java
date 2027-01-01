package com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedGantryShaft;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ContraptionCollider;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;
import com.simibubi.create.content.contraptions.gantry.GantryContraptionEntity;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlock;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencerInstructions;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedGantryCarriageBlockEntity extends GantryCarriageBlockEntity implements IOwnable {
    private final Owner owner = new Owner();
    private boolean assembleNextTickR;

    public ReinforcedGantryCarriageBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Override
    public void queueAssembly() {
        assembleNextTickR = true;
    }

    @Override
    public void tick() {
        super.tick();

        if (level.isClientSide)
            return;

        if (assembleNextTickR) {
            tryAssembleReinforced();
            assembleNextTickR = false;
        }
    }

    private void tryAssembleReinforced() {
        BlockState blockState = getBlockState();
        if (!(blockState.getBlock() instanceof GantryCarriageBlock))
            return;

        Direction direction = blockState.getValue(GantryCarriageBlock.FACING);
        ReinforcedGantryContraption contraption = new ReinforcedGantryContraption(direction, owner);

        BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(direction.getOpposite()));
        if (!(blockEntity instanceof GantryShaftBlockEntity shaftBE))
            return;
        BlockState shaftState = shaftBE.getBlockState();
        if (!AllBlocks.GANTRY_SHAFT.has(shaftState))
            return;

        float pinionMovementSpeed = shaftBE.getPinionMovementSpeed();
        Direction shaftOrientation = shaftState.getValue(GantryShaftBlock.FACING);
        Direction movementDirection = shaftOrientation;
        if (pinionMovementSpeed < 0)
            movementDirection = movementDirection.getOpposite();

        try {
            lastException = null;
            if (!contraption.assemble(level, worldPosition))
                return;

            sendData();
        } catch (AssemblyException e) {
            lastException = e;
            sendData();
            return;
        }
        if (ContraptionCollider.isCollidingWithWorld(level, contraption, worldPosition.relative(movementDirection),
                movementDirection))
            return;

        if (contraption.containsBlockBreakers())
            award(AllAdvancements.CONTRAPTION_ACTORS);

        contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
        GantryContraptionEntity movedContraption =
                GantryContraptionEntity.create(level, contraption, shaftOrientation);
        BlockPos anchor = worldPosition;
        movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
        AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(level, worldPosition);
        level.addFreshEntity(movedContraption);

        if (shaftBE.sequenceContext != null
                && shaftBE.sequenceContext.instruction() == SequencerInstructions.TURN_DISTANCE)
            movedContraption.limitMovement(shaftBE.sequenceContext.getEffectiveValue(shaftBE.getTheoreticalSpeed()));
    }

    @Override
    protected void read(CompoundTag compound, boolean clientPacket) {
        owner.load(compound);
        super.read(compound, clientPacket);
    }

    @Override
    protected void write(CompoundTag tag, boolean clientPacket) {
        owner.save(tag, needsValidation());
        super.write(tag, clientPacket);
    }

    @Override public Owner getOwner() { return owner; }
    @Override public void setOwner(String uuid, String name) { owner.set(uuid, name); setChanged(); }
}
