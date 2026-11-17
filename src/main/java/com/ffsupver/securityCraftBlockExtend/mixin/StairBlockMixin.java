package com.ffsupver.securityCraftBlockExtend.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStairsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 让原版 StairBlock.isStairs() 也能识别 ReinforcedStairsBlock，
 * 从而允许原版楼梯与加固楼梯在相邻时正确生成 OUTER/INNER 转角形状。
 */
@Mixin(StairBlock.class)
public class StairBlockMixin {

    @Inject(method = "isStairs", at = @At("HEAD"), cancellable = true)
    private static void securitycraft$alsoAcceptReinforcedStairs(
            BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (state.getBlock() instanceof ReinforcedStairsBlock) {
            cir.setReturnValue(true);
        }
    }
}