package com.ffsupver.securityCraftBlockExtend;

import com.ffsupver.securityCraftBlockExtend.item.ChainedUniversalBlockReinforcer.ChainedUniversalBlockReinforcerItemRenderer;
import com.ffsupver.securityCraftBlockExtend.item.Explosion.ExplosionRenderer;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEScreens;
import com.ffsupver.securityCraftBlockExtend.screen.ChainedUniversalBlockReinforcerScreen;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.api.IOwnable;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.Map;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = SecurityCraftBlockExtend.MODID, bus = Bus.MOD, value = Dist.CLIENT)
public class SCBEClientHandler {

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        for (Supplier<? extends Block> reg : SCBEBlocks.getReinforcedTintBlocks()) {
            event.register(SCBEClientHandler::reinforcedBlockColor, reg.get());
            SecurityCraftBlockExtend.LOGGER.info("Registered block color for " + reg.get().getDescriptionId());
        }
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        for (Supplier<? extends Block> reg : SCBEBlocks.getReinforcedTintBlocks()) {
            event.register(SCBEClientHandler::reinforcedItemColor, reg.get());
        }
    }

    // ---------- 抽取出来的颜色计算逻辑 ----------

    private static int reinforcedBlockColor(BlockState state, BlockAndTintGetter level,
                                            BlockPos pos, int tintIndex) {
        if (tintIndex != 0) return 0xFFFFFF;

        int baseTint = 0xFFFFFF;

        for (Map.Entry<Supplier<? extends Block>, SCBEBlocks.ColorProcessor> entry
                : SCBEBlocks.REINFORCED_TINT_BLOCK_PROCESSORS.entrySet()) {
            Block block = entry.getKey().get();
            if (block != null && state.is(block)) {
                baseTint = entry.getValue().process(state, level, pos, tintIndex, baseTint);
            }
        }

        IOwnable ownable = null;
        if (level != null && pos != null) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof IOwnable o) ownable = o;
        }

        return ClientHandler.mixWithReinforcedTintIfEnabled(baseTint, ownable);
    }

    private static int reinforcedItemColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 0) return 0xFFFFFF;

        int baseTint = 0xFFFFFF;
        Block itemBlock = Block.byItem(stack.getItem());

        if (itemBlock != null) {
            for (Map.Entry<Supplier<? extends Block>, SCBEBlocks.ColorProcessor> entry
                    : SCBEBlocks.REINFORCED_TINT_BLOCK_PROCESSORS.entrySet()) {
                Block block = entry.getKey().get();
                if (block != null && itemBlock == block) {
                    baseTint = entry.getValue().processItem(stack, tintIndex, baseTint);
                }
            }
        }

        return ClientHandler.mixWithReinforcedTintIfEnabled(baseTint, null);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event){
        MinecraftForge.EVENT_BUS.register(ChainedUniversalBlockReinforcerItemRenderer.class);
        MinecraftForge.EVENT_BUS.register(ExplosionRenderer.class);
        event.enqueueWork(()->{
            MenuScreens.register(SCBEScreens.CHAINED_UNIVERSAL_BLOCK_REINFORCER.get(), ChainedUniversalBlockReinforcerScreen::new);
        });
    }
}