package com.ffsupver.securityCraftBlockExtend.mixin;

import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks;
import com.simibubi.create.content.contraptions.Contraption;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Contraption.class)
public abstract class ContraptionMixin {
    @Redirect(
            method = "moveBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z",
                    ordinal = 2
            ),remap = false
    )
    private boolean securitycraft$gantryCarriageHasInMoveBlock(BlockEntry<?> entry, BlockState state) {
        return entry.has(state)
                || CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE.has(state);
    }

    @Redirect(
            method = "moveGantryShaft",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z",
                    ordinal = 1
            ),remap = false
    )
    private boolean securitycraft$gantryCarriageHasInMoveGantryShaft(BlockEntry<?> entry, BlockState state) {
        return entry.has(state)
                || CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE.has(state);
    }
}