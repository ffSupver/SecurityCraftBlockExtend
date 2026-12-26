package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ReinforcedCapacitorBlockModel extends BakedModelWrapper<BakedModel> {

    public ReinforcedCapacitorBlockModel(BakedModel original) {
        super(original);
    }

    // 物品渲染
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
        return tintQuads(originalModel.getQuads(state, side, rand));
    }

    // 方块渲染
    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                    RandomSource rand, ModelData data, @Nullable RenderType renderType) {
        return tintQuads(originalModel.getQuads(state, side, rand, data, renderType));
    }

    private static List<BakedQuad> tintQuads(List<BakedQuad> originalQuads) {
        if (originalQuads.isEmpty()) return originalQuads;
        List<BakedQuad> tinted = new ArrayList<>(originalQuads.size());
        for (BakedQuad q : originalQuads) {
            if (q.isTinted()) {
                tinted.add(q);
            } else {
                tinted.add(new BakedQuad(
                        q.getVertices(),
                        0,
                        q.getDirection(),
                        q.getSprite(),
                        q.isShade(),
                        q.hasAmbientOcclusion()
                ));
            }
        }
        return tinted;
    }

    @Override
    public @NotNull BakedModel applyTransform(ItemDisplayContext transformType, PoseStack poseStack, boolean applyLeftHandTransform) {
        this.getTransforms().getTransform(transformType).apply(applyLeftHandTransform, poseStack);
        return this;
    }

    @Override
    public @NotNull List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
        return List.of(this);
    }


    public static void register(RegistryObject<? extends Block> reg, ModelEvent.ModifyBakingResult event){
        Block block = reg.get();
        ResourceLocation blockLoc = reg.getId(); // 你的方块注册名

        block.getStateDefinition().getPossibleStates().forEach(state -> {
            ModelResourceLocation modelLoc = BlockModelShaper.stateToModelLocation(blockLoc, state);
            wrapIfPresent(event, modelLoc);
        });

        // 2. 物品模型 ★
        ModelResourceLocation itemModelLoc = new ModelResourceLocation(blockLoc, "inventory");
        wrapIfPresent(event, itemModelLoc);
    }

    private static void wrapIfPresent(ModelEvent.ModifyBakingResult event, ModelResourceLocation loc) {
        event.getModels().computeIfPresent(loc, (k, original) -> {
            if (original instanceof ReinforcedCapacitorBlockModel) return original;
            return new ReinforcedCapacitorBlockModel(original);
        });
    }
}