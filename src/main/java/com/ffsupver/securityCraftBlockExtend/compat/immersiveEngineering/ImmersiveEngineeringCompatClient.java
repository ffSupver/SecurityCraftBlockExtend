package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering;

import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlockModel;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public class ImmersiveEngineeringCompatClient {
    public static void register(IEventBus eventBus) {
        eventBus.addListener(ImmersiveEngineeringCompatClient::onModelEvent);
    }

    private static void onModelEvent(ModelEvent.ModifyBakingResult event) {
        ReinforcedCapacitorBlockModel.register(
                ImmersiveEngineeringCompat.REINFORCED_CAPACITOR_HV,
                event
        );
        ReinforcedCapacitorBlockModel.register(
                ImmersiveEngineeringCompat.REINFORCED_CAPACITOR_MV,
                event
        );
        ReinforcedCapacitorBlockModel.register(
                ImmersiveEngineeringCompat.REINFORCED_CAPACITOR_LV,
                event
        );
    }
}