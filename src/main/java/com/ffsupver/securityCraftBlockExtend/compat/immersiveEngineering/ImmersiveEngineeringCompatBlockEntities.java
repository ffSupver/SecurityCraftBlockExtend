package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering;

import blusunrize.immersiveengineering.common.config.IEServerConfig;
import blusunrize.immersiveengineering.common.register.IEBlockEntities;
import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlock;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ImmersiveEngineeringCompat.*;

public class ImmersiveEngineeringCompatBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, SecurityCraftBlockExtend.MODID);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_HV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_hv",IEServerConfig.MACHINES.hvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.HV,REINFORCED_CAPACITOR_HV);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_MV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_mv",IEServerConfig.MACHINES.mvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.MV,REINFORCED_CAPACITOR_MV);
    public static final RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> REINFORCED_CAPACITOR_LV_ENTITY = registerReinforcedCapacitor("reinforced_capacitor_lv",IEServerConfig.MACHINES.lvCapConfig,ReinforcedCapacitorBlockEntity.CapacitorTypes.LV,REINFORCED_CAPACITOR_LV);

    private static RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>> registerReinforcedCapacitor(String name, IEServerConfig.Machines.CapacitorConfig capConfig, ReinforcedCapacitorBlockEntity.CapacitorTypes type,RegistryObject<ReinforcedCapacitorBlock> block){
        return BLOCK_ENTITIES.register(
                name, IEBlockEntities.makeType((pos, state)->new ReinforcedCapacitorBlockEntity(capConfig,pos,state, type),block)
        );
    }

    public static void register(IEventBus eventBus){
        BLOCK_ENTITIES.register(eventBus);
    }
}
