package com.ffsupver.securityCraftBlockExtend.item.Explosion;

import com.ffsupver.securityCraftBlockExtend.Config;
import com.ffsupver.securityCraftBlockExtend.util.BlockUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class Explosion extends Item {
    public static final String EXPLOSION_POWER_NBT_KEY = "explosionPower";
    public Explosion(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)){
            return InteractionResultHolder.fail(itemstack);
        }

        BlockPos targetPos = BlockUtil.getTargetBlockPos(player, 0.0F, Config.chainedReinforcerInteractRange);
        int explosionPower = getExplosionPower(itemstack);
        if (targetPos != null){
            player.getCooldowns().addCooldown(this, 10);
            if (player instanceof ServerPlayer serverPlayer){
                serverPlayer.connection.send(new ClientboundCooldownPacket(this, 10));
                Vec3 offset = player.position().subtract(targetPos.getCenter());
                offset = offset.normalize();
                Vec3 explosionPosition = targetPos.getCenter().add(offset);
                level.explode(player,explosionPosition.x,explosionPosition.y,explosionPosition.z,explosionPower, Level.ExplosionInteraction.TNT);
            }
            return InteractionResultHolder.success(itemstack);
        }else {
            if (player.isShiftKeyDown()){
                explosionPower = explosionPower - 1;
            }else {
                explosionPower = explosionPower + 1;
            }
            player.setItemInHand(hand,setExplosionPower(itemstack, explosionPower));
            return InteractionResultHolder.success(itemstack);
        }
    }

    public ItemStack setExplosionPower(ItemStack stack, int power) {
        if (power < 1){
            power = 1;
        }
        stack.getOrCreateTag().putInt(EXPLOSION_POWER_NBT_KEY, power);
        return stack;
    }

    public int getExplosionPower(ItemStack stack) {
        if (!stack.getOrCreateTag().contains(EXPLOSION_POWER_NBT_KEY, Tag.TAG_INT)){
            return 4;
        }
        return stack.getOrCreateTag().getInt(EXPLOSION_POWER_NBT_KEY);
    }

    @Override
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
        pTooltipComponents.add(Component.translatable("tooltip.securitycraft_block_extend.explosion",getExplosionPower(pStack)));
    }
}
