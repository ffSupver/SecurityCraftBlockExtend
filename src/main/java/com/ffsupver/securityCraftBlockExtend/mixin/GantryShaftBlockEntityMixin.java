package com.ffsupver.securityCraftBlockExtend.mixin;

import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks;
import com.simibubi.create.content.kinetics.gantry.GantryShaftBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GantryShaftBlockEntity.class)
public class GantryShaftBlockEntityMixin {
    @Redirect(method = "checkAttachedCarriageBlocks",at = @At(
            value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
    ),
            require = 1,remap = false)
    public boolean checkAttachedCarriageBlocks(BlockEntry<?> entry, BlockState state) {
        return  entry.has(state) || CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE.has(state);
    }

    @Redirect(
            method = "propagateRotationTo",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            require = 1,remap = false
    )
    private boolean redirectHasPropagate(BlockEntry<?> entry, BlockState state) {
        return entry.has(state) || CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE.has(state);
    }

    @Redirect(
            method = "isCustomConnection",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tterrag/registrate/util/entry/BlockEntry;has(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            ),
            require = 1,remap = false
    )
    private boolean redirectHasIsCustomConnection(BlockEntry<?> entry, BlockState state) {
        return entry.has(state) || CreateReinforcedBlocks.REINFORCED_GANTRY_CARRIAGE.has(state);
    }
}
