package com.ffsupver.securityCraftBlockExtend.mixin;

import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.ReinforcedCatwalkStairBlock;
import com.github.talrey.createdeco.items.RailingBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RailingBlockItem.class)
public class RailingBlockItemMixin {
    @Inject(method = "useOn", at = @At(value = "INVOKE", target = "Lcom/github/talrey/createdeco/items/RailingBlockItem;getBlock()Lnet/minecraft/world/level/block/Block;"), cancellable = true)
    public void useOn(UseOnContext ctx, CallbackInfoReturnable<InteractionResult> cir) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ReinforcedCatwalkStairBlock){
            cir.setReturnValue(InteractionResult.PASS);
        }
    }
}
