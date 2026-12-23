package com.ffsupver.securityCraftBlockExtend.item.Explosion;

import com.ffsupver.securityCraftBlockExtend.Config;
import com.ffsupver.securityCraftBlockExtend.util.BlockUtil;
import com.ffsupver.securityCraftBlockExtend.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class ExplosionRenderer {
    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;

        if (player.isSpectator()) return;

        ItemStack heldItem = player.getMainHandItem();
        if (heldItem.getItem() instanceof Explosion) {
            BlockPos targetPos = BlockUtil.getTargetBlockPos(player,0, Config.chainedReinforcerInteractRange);
            if (targetPos != null){
                PoseStack poseStack = event.getPoseStack();
                Vec3 camPos = event.getCamera().getPosition();

                poseStack.pushPose();
                poseStack.translate(
                        targetPos.getX() - camPos.x,
                        targetPos.getY() - camPos.y,
                        targetPos.getZ() - camPos.z
                );

                AABB aabb2 = mc.level.getBlockState(targetPos)
                        .getShape(mc.level, targetPos)
                        .bounds()
                        .inflate(0.002);
                RenderUtil.renderAABB(poseStack,mc,aabb2,1,0.7f,0.7f,1);

                poseStack.popPose();
            }
        }
    }
}
