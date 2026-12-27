package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock;

import blusunrize.immersiveengineering.common.blocks.metal.EnergyConnectorBlockEntity;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Owner;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ImmersiveEngineeringCompatBlockEntities.*;

public class ReinforcedConnectorBlockEntity extends EnergyConnectorBlockEntity implements IOwnable {
    private Owner owner = new Owner();
    private EntityTypes entityTypes;
    public ReinforcedConnectorBlockEntity(BlockEntityType<? extends EnergyConnectorBlockEntity> type, BlockPos pos, BlockState state,EntityTypes entityTypes) {
        super(type, pos, state);
    }

    public ReinforcedConnectorBlockEntity(BlockPos pos, BlockState state,EntityTypes entityTypes) {
        super(entityTypes.type, entityTypes.relay, pos, state);
        this.entityTypes = entityTypes;
    }

    @Override
    public BlockEntityType<?> getType() {
        return entityTypes.entityType.get().get();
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
    public void readCustomNBT(@NotNull CompoundTag nbt, boolean descPacket) {
        owner.load(nbt.getCompound("owner"));
        super.readCustomNBT(nbt, descPacket);
    }

    @Override
    public void writeCustomNBT(CompoundTag nbt, boolean descPacket) {
        CompoundTag tag = new CompoundTag();
        owner.save(tag, needsValidation());
        nbt.put("owner", tag);
        super.writeCustomNBT(nbt, descPacket);
    }

    public enum EntityTypes {
        LV_RELAY(()->REINFORCED_ENERGY_CONNECTOR_LV_ENTITY_RELAY,"LV",true),
        LV(()->REINFORCED_ENERGY_CONNECTOR_LV_ENTITY,"LV",false),
        MV_RELAY(()->REINFORCED_ENERGY_CONNECTOR_MV_ENTITY_RELAY,"MV",true),
        MV(()->REINFORCED_ENERGY_CONNECTOR_MV_ENTITY,"MV",false),
        HV_RELAY(()->REINFORCED_ENERGY_CONNECTOR_HV_ENTITY_RELAY,"HV",true),
        HV(()->REINFORCED_ENERGY_CONNECTOR_HV_ENTITY,"HV",false);
        private final Supplier<RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>>> entityType;
        public final String type;
        public final boolean relay;
        EntityTypes(Supplier<RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>>> entityType, String type, boolean relay) {
            this.entityType = entityType;
            this.type = type;
            this.relay = relay;
        }
    }
}
