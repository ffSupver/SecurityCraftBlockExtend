package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.github.talrey.createdeco.blocks.CageLampBlock;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.util.OwnerUtil.canInteract;

public class ReinforcedCageLampBlock extends CageLampBlock implements IReinforcedBlock, EntityBlock {
    private final Supplier<CageLampBlock> vanillaBlock;
    public ReinforcedCageLampBlock(Properties props, Supplier<CageLampBlock> vanillaBlock) {
        super(props, vanillaBlock.get().particle.getColor());
        this.vanillaBlock = vanillaBlock;
    }

    @Override
    public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
        if (canInteract(context.getLevel(), context.getClickedPos(), context.getPlayer())){
            return super.onSneakWrenched(state, context);
        }
        return InteractionResult.FAIL;
    }

    @Override
    public Block getVanillaBlock() {
        return vanillaBlock.get();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (canInteract(level, pos, player)){
            return super.use(state, level, pos, player, hand, hit);
        }else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState pState, @Nullable LivingEntity placer, ItemStack pStack) {
        if (placer instanceof Player player)
            MinecraftForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
        super.setPlacedBy(level, pos, pState, placer, pStack);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnableBlockEntity(pos, state);
    }
}
