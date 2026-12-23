package com.ffsupver.securityCraftBlockExtend.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;

public final class RenderUtil {
    public static void renderAABB(PoseStack poseStack, Minecraft mc, AABB aabb2, float red, float green, float blue, float alpha){
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineConsumer = bufferSource.getBuffer(RenderType.lines());

        LevelRenderer.renderLineBox(poseStack, lineConsumer, aabb2, red, green, blue, alpha);

        bufferSource.endBatch(RenderType.lines());
    }
}
