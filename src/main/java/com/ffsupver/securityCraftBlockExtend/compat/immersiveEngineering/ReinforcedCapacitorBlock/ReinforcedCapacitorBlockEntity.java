package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock;

import blusunrize.immersiveengineering.common.blocks.metal.CapacitorBlockEntity;
import blusunrize.immersiveengineering.common.config.IEServerConfig;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ImmersiveEngineeringCompatBlockEntities.*;

public class ReinforcedCapacitorBlockEntity extends CapacitorBlockEntity implements IOwnable {
    private Owner owner = new Owner();
    private final CapacitorTypes type;
    public ReinforcedCapacitorBlockEntity(IEServerConfig.Machines.CapacitorConfig configValues, BlockPos pos, BlockState state, CapacitorTypes type) {
        super(configValues, pos, state);
        this.type = type;
    }

    @Override
    public BlockEntityType<?> getType() {
        return type != null ? type.entityType.get().get() : CapacitorTypes.LV.entityType.get().get();
    }

    @Override
    public Owner getOwner() {
        return owner;
    }

    @Override
    public void setOwner(String uuid, String name) {
        owner = new Owner(name,uuid);
        setChanged();
    }

    @Override
    public void readCustomNBT(CompoundTag nbt, boolean descPacket) {
        type.writeNbt(nbt);
        owner.load(nbt.getCompound("owner"));
        super.readCustomNBT(nbt, descPacket);
    }

    @Override
    public void writeCustomNBT(CompoundTag nbt, boolean descPacket) {
        if (type != null){
            type.writeNbt(nbt);
        }
        CompoundTag tag = new CompoundTag();
        owner.save(tag, needsValidation());
        nbt.put("owner", tag);
        super.writeCustomNBT(nbt, descPacket);
    }

    public enum CapacitorTypes {
        HV(()->REINFORCED_CAPACITOR_HV_ENTITY),MV(()->REINFORCED_CAPACITOR_MV_ENTITY),LV(()->REINFORCED_CAPACITOR_LV_ENTITY);
        private final Supplier<RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>>> entityType;
        CapacitorTypes(Supplier<RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>>> entityType) {
            this.entityType = entityType;
        }

        public void writeNbt(CompoundTag nbt){
            nbt.putString("type", name());
        }
        public static CapacitorTypes readNbt(CompoundTag nbt){
            if(nbt.contains("type")) {
                return CapacitorTypes.valueOf(nbt.getString("type"));
            }
            return LV;
        }
    }
}
