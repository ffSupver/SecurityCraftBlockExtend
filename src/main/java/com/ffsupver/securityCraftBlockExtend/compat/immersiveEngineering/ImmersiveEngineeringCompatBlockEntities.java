package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering;

import blusunrize.immersiveengineering.common.config.IEServerConfig;
import blusunrize.immersiveengineering.common.register.IEBlockEntities;
import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlock;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlockEntity;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock.ReinforcedConnectorBlockEntity;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ImmersiveEngineeringCompat.*;
import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock.ReinforcedConnectorBlockEntity.EntityTypes.*;

public class ImmersiveEngineeringCompatBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SecurityCraftBlockExtend.MODID);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_HV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_hv",IEServerConfig.MACHINES.hvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.HV,REINFORCED_CAPACITOR_HV);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_MV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_mv",IEServerConfig.MACHINES.mvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.MV,REINFORCED_CAPACITOR_MV);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_LV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_lv",IEServerConfig.MACHINES.lvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.LV,REINFORCED_CAPACITOR_LV);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_LV_ENTITY_RELAY = registerReinforcedEnergyConnector(LV_RELAY);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_LV_ENTITY = registerReinforcedEnergyConnector(LV);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_MV_ENTITY_RELAY = registerReinforcedEnergyConnector(MV_RELAY);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_MV_ENTITY = registerReinforcedEnergyConnector(MV);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_HV_ENTITY_RELAY = registerReinforcedEnergyConnector(HV_RELAY);
    public static final RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> REINFORCED_ENERGY_CONNECTOR_HV_ENTITY = registerReinforcedEnergyConnector(HV);
    private static RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> registerReinforcedCapacitor(String name, IEServerConfig.Machines.CapacitorConfig capConfig, ReinforcedCapacitorBlockEntity.CapacitorTypes type,RegistryObject<ReinforcedCapacitorBlock> block){
        return BLOCK_ENTITIES.register(
                name, IEBlockEntities.makeType((pos, state)->new ReinforcedCapacitorBlockEntity(capConfig,pos,state, type),block)
        );
    }
    private static RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>> registerReinforcedEnergyConnector(ReinforcedConnectorBlockEntity.EntityTypes entityTypes){
        String name = "reinforced_energy_connector_" + entityTypes.type.toLowerCase(Locale.US) + (entityTypes.relay ? "_relay" : "");
        return BLOCK_ENTITIES.register(name, ()-> new BlockEntityType<>(
                (pos, state) -> new ReinforcedConnectorBlockEntity(pos, state, entityTypes),
                ImmutableSet.of(REINFORCED_ENERGY_CONNECTORS.get(Pair.of(entityTypes.type, entityTypes.relay)).get()), null
        ));
    }

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
