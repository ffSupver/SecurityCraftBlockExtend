package com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedGantryShaft;

import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.mechanicalPiston.ReinforcedContraptionTypes;
import com.simibubi.create.api.contraption.ContraptionType;
import com.simibubi.create.content.contraptions.gantry.GantryContraption;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ReinforcedGantryContraption extends GantryContraption {

    private Owner carriageOwner = new Owner();

    public ReinforcedGantryContraption(Direction facing, Owner owner) {
        super(facing);
        this.carriageOwner = owner;
    }

    public ReinforcedGantryContraption() {}

    @Override
    protected boolean movementAllowed(BlockState state, Level world, BlockPos pos) {
        BlockEntity be = world.getBlockEntity(pos);
        if (be instanceof IOwnable blockOwnable) {
            // 目标是可拥有方块：仅当龙门吊架自身有 Owner 且两者匹配时才允许移动
            if (carriageOwner == null) return false;
            return carriageOwner.isTreatedTheSameAs(blockOwnable.getOwner());
        }
        // 非 IOwnable 方块：回退到 Create 原生逻辑
        return super.movementAllowed(state, world, pos);
    }

    @Override
    public void readNBT(Level world, CompoundTag tag, boolean spawnData) {
        if (tag.contains("owner", CompoundTag.TAG_COMPOUND)){
            carriageOwner.load(tag.getCompound("owner"));
        }
        super.readNBT(world, tag, spawnData);
    }

    @Override
    public CompoundTag writeNBT(boolean spawnPacket) {
        CompoundTag tag = super.writeNBT(spawnPacket);
        if (carriageOwner != null){
            CompoundTag n = new CompoundTag();
            carriageOwner.save(n, false);
            tag.put("owner", n);
        }
        return tag;
    }

    @Override
    public ContraptionType getType() {
        return ReinforcedContraptionTypes.REINFORCED_GANTRY.value();
    }
}