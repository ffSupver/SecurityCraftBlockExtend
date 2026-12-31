package com.ffsupver.securityCraftBlockExtend.dataGen;

import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.compat.Mods;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.flanks255.simplylight.blocks.LampBlock;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackShape;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPaneBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSlabBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStairsBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraftforge.client.model.generators.*;
import net.minecraftforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;
import org.violetmoon.quark.content.building.block.WoodPostBlock;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.util.*;
import java.util.function.Supplier;

public class SCBEBlockStateProvider extends BlockStateProvider {

    private static final Gson GSON = new Gson();
    private final ExistingFileHelper existingFileHelper;

    public SCBEBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, SecurityCraftBlockExtend.MODID, exFileHelper);
        this.existingFileHelper = exFileHelper;
    }

    @Override
    protected void registerStatesAndModels() {
        reinforcedCubeBottomTop(
                "reinforced_reinforced_deepslate",
                SCBEBlocks.REINFORCED_REINFORCED_DEEPSLATE,
                mcLoc("block/reinforced_deepslate_bottom"),
                mcLoc("block/reinforced_deepslate_top"),
                mcLoc("block/reinforced_deepslate_side"),
                null
        );

         reinforcedCubeAll(
                 "reinforced_wet_sponge",
                 SCBEBlocks.REINFORCED_WET_SPONGE,
                 mcLoc("block/wet_sponge"),
                 null
         );

        // 兼容模块方块：统一由 Mods 收集，未加载模块不会返回数据
        Map<Block, List<SCBEBlockModelData>> simpleGroups = new LinkedHashMap<>();
        Map<Block, List<SCBEBlockModelData>> stairsGroups = new LinkedHashMap<>();
        Map<Block, List<SCBEBlockModelData>> slabGroups   = new LinkedHashMap<>();

        for (SCBEBlockModelData data : Mods.collectBlockModelData()) {
            switch (data.type()) {
                case SIMPLE -> simpleGroups
                        .computeIfAbsent(data.block().get(), k -> new ArrayList<>())
                        .add(data);
                case STAIRS -> stairsGroups
                        .computeIfAbsent(data.block().get(), k -> new ArrayList<>())
                        .add(data);
                case SLAB -> slabGroups
                        .computeIfAbsent(data.block().get(), k -> new ArrayList<>())
                        .add(data);
                case WALL -> reinforcedWall(data.name(), (WallBlock) data.block().get(), data.textures());
                case PILLAR -> reinforcedPillar(data.name(), data.block(), data.parentModel(), data.textures());
                case CREATE_CONNECTED_PANE -> reinforcedPane(data.name(), (ReinforcedPaneBlock) data.block().get(), data.renderType(), data.textures());
                case CREATE_BARS -> reinforcedBars(data.name(), (ReinforcedPaneBlock) data.block().get(),
                        data.renderType(), data.textures());
                case CREATE_TRACK -> reinforcedTrack(data);
                case ON2STATE -> reinforcedOn2State(data.name(), data.block().get(),data.parentModel(), data.renderType(), data.textures());
                case VERTICAL_SLAB -> reinforcedVerticalSlab(data.name(), data.block().get(), data.textures(), data.renderType());
                case LADDER -> reinforcedLadder(data.name(), data.block().get(), data.parentModel(), data.textures());
                case PRESSURE_PLATE -> reinforcedPressurePlate(data.name(), data.block().get(), data.parentModel(), data.textures(),data.renderType());
                case BUTTON -> reinforcedButton(data.name(), data.block().get(), data.parentModel(), data.textures(), data.renderType());
                case POST_QUARK -> reinforcedWoodPost(data.name(), data.block().get(), data.parentModel(), data.textures());
                case ENCASED_SHAFT -> reinforcedEncasedShaft(data);
            }
        }

        simpleGroups.forEach(this::simpleGroup);
        stairsGroups.forEach(this::reinforcedStairsGroup);
        slabGroups.forEach(this::reinforcedSlabGroup);
    }

    private void simpleGroup(Block block, List<SCBEBlockModelData> dataList) {
        if (dataList.isEmpty()){
            return;
        }

        List<ModelFile> blockModels = new ArrayList<>();

        for (SCBEBlockModelData data : dataList) {
            blockModels.add(modelWithParent(data.name(), data.parentModel(), data.textures(), data.renderType()));
        }

        if (blockModels.size() == 1){
            simpleBlock(block, blockModels.get(0));
        }else {
            getVariantBuilder(block)
                    .partialState()
                    .addModels(blockModels.stream().map(ConfiguredModel::new).toArray(ConfiguredModel[]::new));
        }

        SCBEBlockModelData first = dataList.get(0);
        String itemModelName = ForgeRegistries.BLOCKS.getKey(block).getPath();
        if (first.itemModel() != null) {
            ItemModelBuilder itemBuilder = itemModels().getBuilder(itemModelName)
                    .parent(new UncheckedModelFile(first.itemModel().parentModel()));
            first.itemModel().textures().forEach(itemBuilder::texture);
        } else {
            itemModels().withExistingParent(itemModelName, modLoc("block/" + first.name()));
        }
    }

    // ========== 通用方法 ==========

    private ModelFile modelWithParent(String name,
                                      ResourceLocation parentModel,
                                      Map<String, ResourceLocation> textures, String renderType
    ){
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        BlockModelBuilder builder = models().getBuilder(name)
                .parent(new UncheckedModelFile(parentModel));

        if (renderType != null && !renderType.isEmpty()) {
            builder.renderType(renderType);
        }

        tex.forEach(builder::texture);

        return builder;
    }

    /**
     * 为方块生成 blockstate、block model 和 item model。
     *
     * @param name        方块注册名（也用作模型文件名）
     * @param block       方块的 RegistryObject
     * @param parentModel 父模型路径，例如 "block/reinforced_cube_all"（securitycraft 命名空间）
     * @param textures    纹理映射，key 为父模型中的占位符（如 "all"、"bottom"、"top"、"side"）
     * @param renderType  渲染类型
     */
    private void reinforcedBlock(String name,
                                 Supplier<? extends Block> block,
                                 ResourceLocation parentModel,
                                 Map<String, ResourceLocation> textures,String renderType,
                                 SCBEBlockModelData itemModel) {
        ModelFile blockModel = modelWithParent(name, parentModel, textures, renderType);

        simpleBlock(block.get(), blockModel);
        if (itemModel != null){
            ItemModelBuilder itemBuilder = itemModels().getBuilder(name)
                    .parent(new UncheckedModelFile(itemModel.parentModel()));
            itemModel.textures().forEach(itemBuilder::texture);
        }else {
            itemModels().withExistingParent(name, modLoc("block/" + name));
        }
    }

    private void reinforcedBlock(String name,
                                 Supplier<? extends Block> block,
                                 ResourceLocation parentModel,
                                 Map<String, ResourceLocation> textures,String renderType) {
        reinforcedBlock(name,block,parentModel,textures,renderType,null);
    }

    /**
     * 便捷方法：父模型为 securitycraft:block/reinforced_cube_all，纹理占位符为 "all"
     */
    private void reinforcedCubeAll(String name,
                                   RegistryObject<? extends Block> block,
                                   ResourceLocation allTexture,String renderType) {
        reinforcedBlock(name, block, securitycraftLoc("block/reinforced_cube_all"), Map.of("all", allTexture),renderType);
    }

    /**
     * 便捷方法：父模型为 securitycraft:block/reinforced_cube_bottom_top，纹理占位符为 bottom/top/side
     */
    private void reinforcedCubeBottomTop(String name,
                                         RegistryObject<? extends Block> block,
                                         ResourceLocation bottom,
                                         ResourceLocation top,
                                         ResourceLocation side,
                                         String renderType) {
        reinforcedBlock(name, block, securitycraftLoc("block/reinforced_cube_bottom_top"), Map.of(
                "bottom", bottom,
                "top", top,
                "side", side
        ), renderType);
    }

    /**
     * 便捷方法：父模型为 securitycraft:block/reinforced_cube_column，纹理占位符为 end/side
     */
    private void reinforcedCubeColumn(String name,
                                      Supplier<? extends Block> block,
                                      ResourceLocation end,
                                      ResourceLocation side,
                                      String renderType) {
        reinforcedBlock(name, block, securitycraftLoc("block/reinforced_cube_column"), Map.of(
                "end", end,
                "side", side
        ), renderType);
    }

    // --- 专用生成方法 ---

    // ============ 楼梯：手动构建变体 ============
    private void reinforcedStairsGroup(Block block, List<SCBEBlockModelData> dataList) {
        if (dataList.isEmpty()) return;

        List<ModelFile> straightModels = new ArrayList<>();
        List<ModelFile> innerModels    = new ArrayList<>();
        List<ModelFile> outerModels    = new ArrayList<>();

        for (SCBEBlockModelData data : dataList) {
            Map<String, ResourceLocation> tex = resolveTextureSet(data.textures());

            ResourceLocation side = firstNonNull(
                    tex.get("side"), tex.get("all"), tex.get("texture"), firstValue(tex));
            ResourceLocation bottom = tex.getOrDefault("bottom", side);
            ResourceLocation top    = tex.getOrDefault("top",    side);

            String modelName = data.name();
            String renderType = data.renderType();

            ModelBuilder<BlockModelBuilder> straightModel = models()
                    .withExistingParent(modelName, securitycraftLoc("block/reinforced_stairs"))
                    .texture("bottom", bottom).texture("top", top).texture("side", side);
            ModelBuilder<BlockModelBuilder> innerModel = models()
                    .withExistingParent(modelName + "_inner", securitycraftLoc("block/reinforced_inner_stairs"))
                    .texture("bottom", bottom).texture("top", top).texture("side", side);
            ModelBuilder<BlockModelBuilder> outerModel = models()
                    .withExistingParent(modelName + "_outer", securitycraftLoc("block/reinforced_outer_stairs"))
                    .texture("bottom", bottom).texture("top", top).texture("side", side);

            if (renderType != null){
                straightModel.renderType(renderType);
                innerModel.renderType(renderType);
                outerModel.renderType(renderType);
            }

            straightModels.add(straightModel);
            innerModels.add(innerModel);
            outerModels.add(outerModel);
        }

        // forAllStatesExcept 返回 ConfiguredModel[]，可一次给一个状态挂多个模型
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(ReinforcedStairsBlock.FACING);
            Half half = state.getValue(ReinforcedStairsBlock.HALF);
            StairsShape shape = state.getValue(ReinforcedStairsBlock.SHAPE);

            int yRot = (int) facing.getClockWise().toYRot();
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                yRot += 270;
            }
            if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                yRot += 90;
            }
            yRot %= 360;
            boolean uvlock = yRot != 0 || half == Half.TOP;
            int xRot = (half == Half.BOTTOM) ? 0 : 180;

            List<ModelFile> models;
            if (shape == StairsShape.STRAIGHT) {
                models = straightModels;
            } else if (shape == StairsShape.INNER_LEFT || shape == StairsShape.INNER_RIGHT) {
                models = innerModels;
            } else {
                models = outerModels;
            }

            // ★ 为每个变体都生成一个 ConfiguredModel，组成数组
            ConfiguredModel[] result = new ConfiguredModel[models.size()];
            for (int i = 0; i < models.size(); i++) {
                result[i] = new ConfiguredModel(models.get(i), xRot, yRot, uvlock);
            }
            return result;
        }, ReinforcedStairsBlock.WATERLOGGED);

        // ---- 物品模型 ----
        SCBEBlockModelData first = dataList.get(0);
        String itemModelName = ForgeRegistries.BLOCKS.getKey(block).getPath();
        if (first.itemModel() != null) {
            ItemModelBuilder itemBuilder = itemModels().getBuilder(itemModelName)
                    .parent(new UncheckedModelFile(first.itemModel().parentModel()));
            first.itemModel().textures().forEach(itemBuilder::texture);
        } else {
            itemModels().withExistingParent(itemModelName, modLoc("block/" + first.name()));
        }
    }

    // ============ 台阶：手动构建变体 ============

    private void reinforcedSlabGroup(Block block, List<SCBEBlockModelData> dataList) {
        if (dataList.isEmpty()) return;

        List<ModelFile> bottomModels = new ArrayList<>();
        List<ModelFile> topModels    = new ArrayList<>();
        List<ModelFile> doubleModels = new ArrayList<>();

        for (SCBEBlockModelData data : dataList) {
            Map<String, ResourceLocation> tex = resolveTextureSet(data.textures());
            ResourceLocation side = firstNonNull(
                    tex.get("side"), tex.get("all"), tex.get("texture"), firstValue(tex));
            ResourceLocation bottom = tex.getOrDefault("bottom", side);
            ResourceLocation top    = tex.getOrDefault("top",    side);

            String modelName = data.name();
            String renderType = data.renderType();

            ModelBuilder<BlockModelBuilder> bottomM = models()
                    .withExistingParent(modelName, securitycraftLoc("block/reinforced_slab"))
                    .texture("bottom", bottom).texture("top", top).texture("side", side);
            ModelBuilder<BlockModelBuilder> topM = models()
                    .withExistingParent(modelName + "_top", securitycraftLoc("block/reinforced_slab_top"))
                    .texture("bottom", bottom).texture("top", top).texture("side", side);
            ModelBuilder<BlockModelBuilder> doubleM = models()
                    .withExistingParent(modelName + "_double", securitycraftLoc("block/reinforced_cube_all"))
                    .texture("all", side);

            if (renderType != null){
                bottomM = bottomM.renderType(renderType);
                topM = topM.renderType(renderType);
                doubleM = doubleM.renderType(renderType);
            }

            bottomModels.add(bottomM);
            topModels.add(topM);
            doubleModels.add(doubleM);
        }

        // ★ 每个状态挂一组模型数组 —— 和 simpleGroup 完全同构
        getVariantBuilder(block)
                .partialState().with(ReinforcedSlabBlock.TYPE, SlabType.BOTTOM)
                .addModels(bottomModels.stream().map(ConfiguredModel::new).toArray(ConfiguredModel[]::new))
                .partialState().with(ReinforcedSlabBlock.TYPE, SlabType.TOP)
                .addModels(topModels.stream().map(ConfiguredModel::new).toArray(ConfiguredModel[]::new))
                .partialState().with(ReinforcedSlabBlock.TYPE, SlabType.DOUBLE)
                .addModels(doubleModels.stream().map(ConfiguredModel::new).toArray(ConfiguredModel[]::new));

        // ---- 物品模型 ----
        SCBEBlockModelData first = dataList.get(0);
        String itemModelName = ForgeRegistries.BLOCKS.getKey(block).getPath();
        if (first.itemModel() != null) {
            ItemModelBuilder itemBuilder = itemModels().getBuilder(itemModelName)
                    .parent(new UncheckedModelFile(first.itemModel().parentModel()));
            first.itemModel().textures().forEach(itemBuilder::texture);
        } else {
            itemModels().withExistingParent(itemModelName, modLoc("block/" + first.name()));
        }
    }

    private void reinforcedWall(String name, WallBlock block, Map<String, ResourceLocation> textures) {
        // wallBlock
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);
        ResourceLocation wall = firstNonNull(
                tex.get("wall"),      // 调用方直接传 {wall: xxx} 时命中
                tex.get("side"),      // parentId 解析结果命中
                tex.get("all"),
                tex.get("texture"),
                firstValue(tex)       // 兜底：任意一个纹理
        );

        ModelFile post = models().getBuilder(name + "_post")
                .parent(new UncheckedModelFile(securitycraftLoc("block/template_reinforced_wall_post")))
                .texture("wall", wall);
        ModelFile side = models().getBuilder(name + "_side")
                .parent(new UncheckedModelFile(securitycraftLoc("block/template_reinforced_wall_side")))
                .texture("wall", wall);
        ModelFile sideTall = models().getBuilder(name + "_side_tall")
                .parent(new UncheckedModelFile(securitycraftLoc("block/template_reinforced_wall_side_tall")))
                .texture("wall", wall);

        getMultipartBuilder(block)
                .part().modelFile(post).addModel()
                .condition(WallBlock.UP, true).end()
                .part().modelFile(side).uvLock(true).addModel()
                .condition(WallBlock.NORTH_WALL, WallSide.LOW).end()
                .part().modelFile(side).uvLock(true).rotationY(90).addModel()
                .condition(WallBlock.EAST_WALL, WallSide.LOW).end()
                .part().modelFile(side).uvLock(true).rotationY(180).addModel()
                .condition(WallBlock.SOUTH_WALL, WallSide.LOW).end()
                .part().modelFile(side).uvLock(true).rotationY(270).addModel()
                .condition(WallBlock.WEST_WALL, WallSide.LOW).end()
                .part().modelFile(sideTall).uvLock(true).addModel()
                .condition(WallBlock.NORTH_WALL, WallSide.TALL).end()
                .part().modelFile(sideTall).uvLock(true).rotationY(90).addModel()
                .condition(WallBlock.EAST_WALL, WallSide.TALL).end()
                .part().modelFile(sideTall).uvLock(true).rotationY(180).addModel()
                .condition(WallBlock.SOUTH_WALL, WallSide.TALL).end()
                .part().modelFile(sideTall).uvLock(true).rotationY(270).addModel()
                .condition(WallBlock.WEST_WALL, WallSide.TALL).end();

        itemModels().withExistingParent(name, securitycraftLoc("block/reinforced_wall_inventory"))
                .texture("wall", wall);
    }

    private void reinforcedPillar(String name,
                                  Supplier<? extends Block> block,
                                  ResourceLocation parentModel,
                                  Map<String, ResourceLocation> textures) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        // end 优先取 end，退化为 top（cube_column 的 top 与 end 相同）
        ResourceLocation end  = firstNonNull(tex.get("end"), tex.get("top"), tex.get("side"));
        ResourceLocation side = firstNonNull(tex.get("side"), tex.get("all"), tex.get("texture"), end);

        // 竖直模型：直接使用 data.parentModel
        ModelFile vertical = models().withExistingParent(name, parentModel)
                .texture("end", end)
                .texture("side", side);

        // 水平模型：父模型换成 horizontal 变体
        ModelFile horizontal = models()
                .withExistingParent(name + "_horizontal",
                        securitycraftLoc("block/reinforced_cube_column_horizontal"))
                .texture("end", end)
                .texture("side", side);

        getVariantBuilder(block.get())
                .forAllStatesExcept(state -> {
                            Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
                            if (axis == Direction.Axis.Y) {
                                return ConfiguredModel.builder()
                                        .modelFile(vertical)
                                        .uvLock(false)
                                        .build();
                            }
                            return ConfiguredModel.builder()
                                    .modelFile(horizontal)
                                    .uvLock(false)
                                    .rotationX(90)
                                    .rotationY(axis == Direction.Axis.X ? 90 : 0)
                                    .build();
                        },
                        BlockStateProperties.WATERLOGGED,
                        BlockStateProperties.NORTH,
                        BlockStateProperties.SOUTH,
                        BlockStateProperties.EAST,
                        BlockStateProperties.WEST
                );

        itemModels().withExistingParent(name, modLoc("block/" + name));
    }


    private void reinforcedPane(String name, ReinforcedPaneBlock block, String renderType,
                                Map<String, ResourceLocation> textures) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        ResourceLocation paneTexture = tex.get("pane");
        ResourceLocation edgeTexture = tex.get("edge");

        if (edgeTexture == null || paneTexture == null){
            SecurityCraftBlockExtend.LOGGER.debug("parent texture:{} textures:{}", tex, textures);
            throw new RuntimeException("Missing texture for reinforced pane: " + name+" block: "+block);
        }

        ModelFile post     = buildPaneModel(name + "_post",     SecurityCraftBlockExtend.asResource("block/connected_glass_pane/post"),     renderType, paneTexture, edgeTexture);
        ModelFile side     = buildPaneModel(name + "_side",     SecurityCraftBlockExtend.asResource("block/connected_glass_pane/side"),     renderType, paneTexture, edgeTexture);
        ModelFile sideAlt  = buildPaneModel(name + "_side_alt", SecurityCraftBlockExtend.asResource("block/connected_glass_pane/side_alt"), renderType, paneTexture, edgeTexture);
        ModelFile noSide   = buildPaneModel(name + "_noside",     SecurityCraftBlockExtend.asResource("block/connected_glass_pane/noside"),     renderType, paneTexture, edgeTexture);
        ModelFile noSideAlt= buildPaneModel(name + "_noside_alt", SecurityCraftBlockExtend.asResource("block/connected_glass_pane/noside_alt"), renderType, paneTexture, edgeTexture);

        getMultipartBuilder(block)
                .part().modelFile(post).addModel().end()

                .part().modelFile(side).addModel()
                .condition(BlockStateProperties.NORTH, true).end()

                .part().modelFile(noSide).addModel()
                .condition(BlockStateProperties.NORTH, false).end()

                .part().modelFile(side).rotationY(90).addModel()
                .condition(BlockStateProperties.EAST, true).end()

                .part().modelFile(sideAlt).addModel()
                .condition(BlockStateProperties.SOUTH, true).end()

                .part().modelFile(sideAlt).rotationY(90).addModel()
                .condition(BlockStateProperties.WEST, true).end()

                .part().modelFile(noSideAlt).addModel()
                .condition(BlockStateProperties.EAST, false).end()

                .part().modelFile(noSideAlt).rotationY(90).addModel()
                .condition(BlockStateProperties.SOUTH, false).end()

                .part().modelFile(noSide).rotationY(270).addModel()
                .condition(BlockStateProperties.WEST, false).end();

        // 物品模型：使用原版 item/generated
        itemModels().withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", paneTexture);
    }

    /**
     * 构造单个 pane 模型。
     * @param edgeTexture 为 null 时仅设置 pane 纹理（noside 系列只需要 pane）。
     */
    private ModelFile buildPaneModel(String name, ResourceLocation parentPath, String renderType,
                                     ResourceLocation paneTexture, ResourceLocation edgeTexture) {
        Map<String, ResourceLocation> textures = new HashMap<>();
        textures.put("pane", paneTexture);
        if (edgeTexture != null) {
            textures.put("edge", edgeTexture);
        }
        return buildSubModel(name, parentPath, renderType, textures);
    }

    private void reinforcedBars(String name, ReinforcedPaneBlock block, String renderType,
                                Map<String, ResourceLocation> textures) {
        // 六个部件模型，父模型全部指向 Create 的 bars 模板
        ModelFile postEnds = buildSubModel(name + "_post_ends", Create.asResource("block/bars/post_ends"), renderType, textures);
        ModelFile post     = buildSubModel(name + "_post",      Create.asResource("block/bars/post"),      renderType, textures);
        ModelFile cap      = buildSubModel(name + "_cap",       Create.asResource("block/bars/cap"),       renderType, textures);
        ModelFile capAlt   = buildSubModel(name + "_cap_alt",   Create.asResource("block/bars/cap_alt"),   renderType, textures);
        ModelFile side     = buildSubModel(name + "_side",      Create.asResource("block/bars/side"),      renderType, textures);
        ModelFile sideAlt  = buildSubModel(name + "_side_alt",  Create.asResource("block/bars/side_alt"),  renderType, textures);

        getMultipartBuilder(block)
                // post_ends 恒显示
                .part().modelFile(postEnds).addModel().end()

                // 四周都不连接 → post
                .part().modelFile(post).addModel()
                .condition(BlockStateProperties.NORTH, false)
                .condition(BlockStateProperties.EAST,  false)
                .condition(BlockStateProperties.SOUTH, false)
                .condition(BlockStateProperties.WEST,  false).end()

                // 只有 N/E/S/W 一个方向连接 → cap / cap_alt
                .part().modelFile(cap).addModel()
                .condition(BlockStateProperties.NORTH, true)
                .condition(BlockStateProperties.EAST,  false)
                .condition(BlockStateProperties.SOUTH, false)
                .condition(BlockStateProperties.WEST,  false).end()
                .part().modelFile(cap).rotationY(90).addModel()
                .condition(BlockStateProperties.NORTH, false)
                .condition(BlockStateProperties.EAST,  true)
                .condition(BlockStateProperties.SOUTH, false)
                .condition(BlockStateProperties.WEST,  false).end()
                .part().modelFile(capAlt).addModel()
                .condition(BlockStateProperties.NORTH, false)
                .condition(BlockStateProperties.EAST,  false)
                .condition(BlockStateProperties.SOUTH, true)
                .condition(BlockStateProperties.WEST,  false).end()
                .part().modelFile(capAlt).rotationY(90).addModel()
                .condition(BlockStateProperties.NORTH, false)
                .condition(BlockStateProperties.EAST,  false)
                .condition(BlockStateProperties.SOUTH, false)
                .condition(BlockStateProperties.WEST,  true).end()

                // 每个方向连接 → side / side_alt，带朝向旋转
                .part().modelFile(side).addModel()
                .condition(BlockStateProperties.NORTH, true).end()
                .part().modelFile(side).rotationY(90).addModel()
                .condition(BlockStateProperties.EAST,  true).end()
                .part().modelFile(sideAlt).addModel()
                .condition(BlockStateProperties.SOUTH, true).end()
                .part().modelFile(sideAlt).rotationY(90).addModel()
                .condition(BlockStateProperties.WEST,  true).end();

        // 物品模型：使用原版 item/generated
        itemModels().withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", textures.get("bars"));
    }

    private ModelFile buildSubModel(String name,
                                    ResourceLocation parent,
                                    String renderType,
                                    Map<String, ResourceLocation> textures) {
        BlockModelBuilder builder = models().getBuilder(name)
                .parent(new UncheckedModelFile(parent));
        textures.forEach(builder::texture);
        if (renderType != null && !renderType.isEmpty()) {
            builder.renderType(renderType);
        }
        return builder;
    }

    private void reinforcedTrack(SCBEBlockModelData data) {
        String name = data.name();
        Block block = data.block().get();
        String renderType = data.renderType();

        // TrackShape -> Create 原版模型子路径（相对 create:block/track/）
        Map<TrackShape, String> modelByShape = new LinkedHashMap<>();
        // TrackShape -> Y 轴旋转（度数）
        Map<TrackShape, Integer> rotByShape = new HashMap<>();

        modelByShape.put(TrackShape.AE,     "ascending");   rotByShape.put(TrackShape.AE,     270);
        modelByShape.put(TrackShape.AN,     "ascending");   rotByShape.put(TrackShape.AN,     180);
        modelByShape.put(TrackShape.AS,     "ascending");   rotByShape.put(TrackShape.AS,     0);
        modelByShape.put(TrackShape.AW,     "ascending");   rotByShape.put(TrackShape.AW,     90);
        modelByShape.put(TrackShape.CR_D,   "cross_diag");  rotByShape.put(TrackShape.CR_D,   0);
        modelByShape.put(TrackShape.CR_NDX, "cross_d2_xo"); rotByShape.put(TrackShape.CR_NDX, 0);
        modelByShape.put(TrackShape.CR_NDZ, "cross_d2_zo"); rotByShape.put(TrackShape.CR_NDZ, 0);
        modelByShape.put(TrackShape.CR_O,   "cross_ortho"); rotByShape.put(TrackShape.CR_O,   0);
        modelByShape.put(TrackShape.CR_PDX, "cross_d1_xo"); rotByShape.put(TrackShape.CR_PDX, 0);
        modelByShape.put(TrackShape.CR_PDZ, "cross_d1_zo"); rotByShape.put(TrackShape.CR_PDZ, 0);
        modelByShape.put(TrackShape.ND,     "diag_2");      rotByShape.put(TrackShape.ND,     0);
        modelByShape.put(TrackShape.PD,     "diag");        rotByShape.put(TrackShape.PD,     0);
        modelByShape.put(TrackShape.TE,     "teleport");    rotByShape.put(TrackShape.TE,     270);
        modelByShape.put(TrackShape.TN,     "teleport");    rotByShape.put(TrackShape.TN,     180);
        modelByShape.put(TrackShape.TS,     "teleport");    rotByShape.put(TrackShape.TS,     0);
        modelByShape.put(TrackShape.TW,     "teleport");    rotByShape.put(TrackShape.TW,     90);
        modelByShape.put(TrackShape.XO,     "x_ortho");     rotByShape.put(TrackShape.XO,     0);
        modelByShape.put(TrackShape.ZO,     "z_ortho");     rotByShape.put(TrackShape.ZO,     0);

        // 每个唯一模型名生成一个自定义模型文件：<modid>:block/<name>/<modelName>
        // parent 指向 create:block/track/<modelName>，附加 render_type
        Map<String, ModelFile> modelFiles = new HashMap<>();
        for (String modelName : new LinkedHashSet<>(modelByShape.values())) {
            BlockModelBuilder builder = models()
                    .withExistingParent("block/"+name + "/" + modelName,
                            Create.asResource("block/track/" + modelName));
            if (renderType != null && !renderType.isEmpty()) {
                builder.renderType(renderType);
            }
            modelFiles.put(modelName, builder);
        }

        ModelFile airModel = new UncheckedModelFile(mcLoc("block/air"));

        getVariantBuilder(block).forAllStatesExcept(state -> {
            TrackShape shape = state.getValue(TrackBlock.SHAPE);
            String modelName = modelByShape.get(shape);
            if (modelName == null) {
                // TrackShape.NONE
                return ConfiguredModel.builder().modelFile(airModel).build();
            }
            return ConfiguredModel.builder()
                    .modelFile(modelFiles.get(modelName))
                    .rotationY(rotByShape.getOrDefault(shape, 0))
                    .build();
        }, TrackBlock.HAS_BE, TrackBlock.WATERLOGGED);

        // 物品模型：使用原版 item/generated
        itemModels().withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", data.textures().get("item"));
    }

    private void reinforcedOn2State(String name, Block block,ResourceLocation parent, String renderType,
                                    Map<String, ResourceLocation> textures) {
        String onName = parent.getPath().equals("default_on") ? name : name + "_lamp_on";
        String offName = parent.getPath().equals("default_on") ? name + "_lamp_on" : name;
        getVariantBuilder(block)
                .partialState().with(LampBlock.ON,true)
                .addModels(new ConfiguredModel(modelWithParent(
                        onName,modLoc("block/reinforced_lamp"),
                        Map.of("0",textures.get("on_all"),"particle",textures.get("on_all")),
                        renderType
                )))
                .partialState().with(LampBlock.ON,false)
                .addModels(new ConfiguredModel(modelWithParent(
                        offName,modLoc("block/reinforced_lamp"),
                        Map.of("0",textures.get("off_all"),"particle",textures.get("off_all")),
                        renderType
                )));
        itemModels().withExistingParent(name,modLoc("block/"+name));
    }

    private void reinforcedVerticalSlab(String name, Block block,
                                        Map<String, ResourceLocation> textures,
                                        String renderType) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);
        ResourceLocation side   = tex.get("side");
        ResourceLocation bottom = tex.getOrDefault("bottom", side);
        ResourceLocation top    = tex.getOrDefault("top",    side);

        // 竖半砖模型
        BlockModelBuilder slabModel = models().getBuilder(name)
                .parent(new UncheckedModelFile(
                        ResourceLocation.tryBuild("quark", "block/vertical_slab_tinted"))) // 叠加强化颜色
                .texture("bottom", bottom)
                .texture("top",    top)
                .texture("side",   side);
        if (renderType != null && !renderType.isEmpty()) slabModel.renderType(renderType);

        // double 变体
        BlockModelBuilder doubleModel = models().getBuilder(name + "_double")
                .parent(new UncheckedModelFile(securitycraftLoc("block/reinforced_cube_all")))
                .texture("all", side);
        if (renderType != null && !renderType.isEmpty()) doubleModel.renderType(renderType);

        getVariantBuilder(block)
                .partialState().with(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.NORTH)
                .modelForState().modelFile(slabModel).rotationY(0).uvLock(true).addModel()
                .partialState().with(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.SOUTH)
                .modelForState().modelFile(slabModel).rotationY(180).uvLock(true).addModel()
                .partialState().with(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.EAST)
                .modelForState().modelFile(slabModel).rotationY(90).uvLock(true).addModel()
                .partialState().with(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.WEST)
                .modelForState().modelFile(slabModel).rotationY(270).uvLock(true).addModel()
                .partialState().with(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.DOUBLE)
                .modelForState().modelFile(doubleModel).addModel();

        itemModels().withExistingParent(name, modLoc("block/" + name));
    }

    private void reinforcedLadder(String name, Block block,
                                  ResourceLocation parentModel,
                                  Map<String, ResourceLocation> textures) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        // Quark ladder 模板纹理键：texture + particle，都指向同一张图
        ResourceLocation texture = firstNonNull(
                tex.get("texture"),
                tex.get("side"),
                tex.get("all"),
                firstValue(tex)
        );
        ResourceLocation particle = firstNonNull(tex.get("particle"), texture);

        ModelFile ladder = models().getBuilder(name)
                .parent(new UncheckedModelFile(parentModel))
                .texture("texture",  texture)
                .texture("particle", particle);

        getVariantBuilder(block)
                .partialState().with(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
                .modelForState().modelFile(ladder).rotationY(0).addModel()
                .partialState().with(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST)
                .modelForState().modelFile(ladder).rotationY(90).addModel()
                .partialState().with(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH)
                .modelForState().modelFile(ladder).rotationY(180).addModel()
                .partialState().with(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST)
                .modelForState().modelFile(ladder).rotationY(270).addModel();

        itemModels().withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", texture);
    }

    // ========== 工具方法 ==========

    /** 快速创建 minecraft 命名空间的 ResourceLocation */
    public ResourceLocation mcLoc(String path) {
        return ResourceLocation.tryBuild("minecraft", path);
    }
    public static ResourceLocation securitycraftLoc(String path) {
        return ResourceLocation.tryBuild("securitycraft", path);
    }

    // ---------- 纹理读取 ----------

    /**
     * 从 data.textures() 解析出最终使用的纹理集合。
     * - 不含 "parentId"：直接原样返回调用方传入的 textures（保留所有键，不丢弃）。
     * - 含 "parentId"：通过 readBlockTextures 动态读取该方块模型的最终纹理，
     *   返回 side/bottom/top 三个键（side 依次尝试 side/all/texture/particle/任意值/block/<path> 兜底，
     *   bottom 依次尝试 bottom/end，top 依次尝试 top/end，都退化为 side），父模型的其他纹理会保留。
     */
    private Map<String, ResourceLocation> resolveTextureSet(Map<String, ResourceLocation> textures) {
        ResourceLocation parentId = textures.get("parentId");
        if (parentId == null) {
            // 没有 parentId，原样返回，不丢弃任何键
            return textures;
        }

        Map<String, ResourceLocation> parentTex = readBlockTextures(parentId);

        ResourceLocation side = firstNonNull(
                parentTex.get("side"),
                parentTex.get("all"),
                parentTex.get("texture"),
                parentTex.get("particle"),
                firstValue(parentTex),
                fallbackTexture(parentId)
        );
        ResourceLocation bottom = firstNonNull(parentTex.get("bottom"), parentTex.get("end"), side);
        ResourceLocation top    = firstNonNull(parentTex.get("top"),    parentTex.get("end"), side);

        // 保留父模型全部键，再叠加标准键
        Map<String, ResourceLocation> result = new HashMap<>(parentTex);
        result.put("side",   side);
        result.put("bottom", bottom);
        result.put("top",    top);
        return result;
    }

    private void reinforcedPressurePlate(String name, Block block,
                                         ResourceLocation parentModel,
                                         Map<String, ResourceLocation> textures,
                                         String renderType) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        // Quark/vanilla 压力板模板纹理键：texture
        ResourceLocation texture = firstNonNull(
                tex.get("texture"),
                tex.get("side"),
                tex.get("all"),
                firstValue(tex)
        );

        // 从传入的 parentModel 推导 up/down 两个父模型
        String basePath = parentModel.getPath();
        if (basePath.endsWith("_up") || basePath.endsWith("_down")) {
            basePath = basePath.substring(0, basePath.length() - 3);
        }
        ResourceLocation upParent   = ResourceLocation.tryBuild(parentModel.getNamespace(), basePath + "_up");
        ResourceLocation downParent = ResourceLocation.tryBuild(parentModel.getNamespace(), basePath + "_down");

        BlockModelBuilder up = models().getBuilder(name)
                .parent(new UncheckedModelFile(upParent))
                .texture("texture", texture);
        BlockModelBuilder down = models().getBuilder(name + "_down")
                .parent(new UncheckedModelFile(downParent))
                .texture("texture", texture);
        if (renderType != null && !renderType.isEmpty()) {
            up.renderType(renderType);
            down.renderType(renderType);
        }

        getVariantBuilder(block)
                .partialState().with(BlockStateProperties.POWERED, false)
                .modelForState().modelFile(up).addModel()
                .partialState().with(BlockStateProperties.POWERED, true)
                .modelForState().modelFile(down).addModel();

        itemModels().withExistingParent(name, modLoc("block/" + name));
    }

    private void reinforcedButton(String name, Block block,
                                  ResourceLocation parentModel,
                                  Map<String, ResourceLocation> textures,
                                  String renderType) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        // Quark/vanilla 按钮模板纹理键：texture
        ResourceLocation texture = firstNonNull(
                tex.get("texture"),
                tex.get("side"),
                tex.get("all"),
                firstValue(tex)
        );

        // 从传入的 parentModel 推导 pressed 父模型
        // 传入的 parentModel 就是 reinforced_button，pressed = reinforced_button_pressed
        String basePath = parentModel.getPath();
        if (basePath.endsWith("_pressed")) {
            basePath = basePath.substring(0, basePath.length() - "_pressed".length());
        }
        ResourceLocation normalParent  = ResourceLocation.tryBuild(parentModel.getNamespace(), basePath);
        ResourceLocation pressedParent = ResourceLocation.tryBuild(parentModel.getNamespace(), basePath + "_pressed");

        BlockModelBuilder normal = models().getBuilder(name)
                .parent(new UncheckedModelFile(normalParent))
                .texture("texture", texture);
        BlockModelBuilder pressed = models().getBuilder(name + "_pressed")
                .parent(new UncheckedModelFile(pressedParent))
                .texture("texture", texture);
        if (renderType != null && !renderType.isEmpty()) {
            normal.renderType(renderType);
            pressed.renderType(renderType);
        }

        // 与 vanilla BlockStateProvider.buttonBlock 相同的旋转规则：
        //   FLOOR   → rotX=0，rotY = opposite(facing).toYRot()
        //   WALL    → rotX=90, uvLock, rotY = opposite(facing).toYRot()
        //   CEILING → rotX=180, rotY = facing.toYRot()
        getVariantBuilder(block).forAllStates(state -> {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            AttachFace face = state.getValue(BlockStateProperties.ATTACH_FACE);
            boolean powered = state.getValue(BlockStateProperties.POWERED);

            return ConfiguredModel.builder()
                    .modelFile(powered ? pressed : normal)
                    .rotationX(face == AttachFace.FLOOR ? 0 : (face == AttachFace.WALL ? 90 : 180))
                    .rotationY((int) (face == AttachFace.CEILING ? facing : facing.getOpposite()).toYRot())
                    .uvLock(face == AttachFace.WALL)
                    .build();
        });

        // 物品模型：securitycraft:block/reinforced_button_inventory
        itemModels().withExistingParent(name, securitycraftLoc("block/reinforced_button_inventory"))
                .texture("texture", texture);
    }

    private void reinforcedWoodPost(String name, Block block,ResourceLocation postParentModel,
                                    Map<String, ResourceLocation> textures) {
        Map<String, ResourceLocation> tex = resolveTextureSet(textures);

        // post 主体纹理
        ResourceLocation texture = firstNonNull(
                tex.get("texture"),
                tex.get("side"),
                tex.get("all"),
                firstValue(tex),
                fallbackTexture(ForgeRegistries.BLOCKS.getKey(block))
        );

        // connect 纹理：默认与 post 相同；若原方块有独立的 xxx_post_connect 模型，则读取它的贴图
        ResourceLocation connectTexture = texture;
        ResourceLocation parentId = textures.get("parentId");
        if (parentId != null) {
            ResourceLocation connectModelLoc = ResourceLocation.tryBuild(
                    parentId.getNamespace(),
                    "block/" + parentId.getPath() + "_connect"
            );
            Map<String, ResourceLocation> connectTex = collectModelTextures(connectModelLoc, 0);
            ResourceLocation t = connectTex.get("texture");
            if (t != null) {
                connectTexture = t;
            }
        }

        // 三个带 tint 的自定义模型
        ModelFile postModel = models().getBuilder(name)
                .parent(new UncheckedModelFile(postParentModel))
                .texture("texture", texture);

        ModelFile connectModel = models().getBuilder(name + "_connect")
                .parent(new UncheckedModelFile(modLoc("block/reinforced_post_connect_quark")))
                .texture("texture", connectTexture);

        ModelFile connectTopModel = models().getBuilder(name + "_connect_top")
                .parent(new UncheckedModelFile(modLoc("block/reinforced_post_connect_top_quark")))
                .texture("texture", connectTexture);

        // chain 模型直接引用 quark 的（不受加固染色影响）
        ModelFile chainSmall    = new UncheckedModelFile(modLoc("block/reinforced_chain_small_quark"));
        ModelFile chainSmallTop = new UncheckedModelFile(modLoc("block/reinforced_chain_small_top_quark"));

        MultiPartBlockStateBuilder builder = getMultipartBuilder(block);

        // ===== 主轴（三种 axis）=====
        builder.part().modelFile(postModel).addModel()
                .condition(BlockStateProperties.AXIS, Direction.Axis.Y).end();
        builder.part().modelFile(postModel).rotationX(90).rotationY(90).addModel()
                .condition(BlockStateProperties.AXIS, Direction.Axis.X).end();
        builder.part().modelFile(postModel).rotationX(90).addModel()
                .condition(BlockStateProperties.AXIS, Direction.Axis.Z).end();

        // ===== CHAIN 连接（铁链/灯笼/悬挂告示牌等）=====
        builder.part().modelFile(chainSmall).addModel()
                .condition(WoodPostBlock.SIDES[Direction.DOWN.ordinal()],  WoodPostBlock.PostSideType.CHAIN).end();
        builder.part().modelFile(chainSmallTop).addModel()
                .condition(WoodPostBlock.SIDES[Direction.UP.ordinal()],    WoodPostBlock.PostSideType.CHAIN).end();
        builder.part().modelFile(chainSmallTop).rotationX(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.NORTH.ordinal()], WoodPostBlock.PostSideType.CHAIN).end();
        builder.part().modelFile(chainSmall).rotationX(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.SOUTH.ordinal()], WoodPostBlock.PostSideType.CHAIN).end();
        builder.part().modelFile(chainSmallTop).rotationX(90).rotationY(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.EAST.ordinal()],  WoodPostBlock.PostSideType.CHAIN).end();
        builder.part().modelFile(chainSmall).rotationX(90).rotationY(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.WEST.ordinal()],  WoodPostBlock.PostSideType.CHAIN).end();

        // ===== OTHER_POST 连接（另一根柱子）=====
        builder.part().modelFile(connectModel).addModel()
                .condition(WoodPostBlock.SIDES[Direction.DOWN.ordinal()],  WoodPostBlock.PostSideType.OTHER_POST).end();
        builder.part().modelFile(connectTopModel).addModel()
                .condition(WoodPostBlock.SIDES[Direction.UP.ordinal()],    WoodPostBlock.PostSideType.OTHER_POST).end();
        builder.part().modelFile(connectTopModel).rotationX(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.NORTH.ordinal()], WoodPostBlock.PostSideType.OTHER_POST).end();
        builder.part().modelFile(connectModel).rotationX(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.SOUTH.ordinal()], WoodPostBlock.PostSideType.OTHER_POST).end();
        builder.part().modelFile(connectTopModel).rotationX(90).rotationY(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.EAST.ordinal()],  WoodPostBlock.PostSideType.OTHER_POST).end();
        builder.part().modelFile(connectModel).rotationX(90).rotationY(90).addModel()
                .condition(WoodPostBlock.SIDES[Direction.WEST.ordinal()],  WoodPostBlock.PostSideType.OTHER_POST).end();

        // ===== 物品模型 =====
        if (postParentModel != null && postParentModel.equals(modLoc("block/reinforced_custom_fence_post_quark"))){
            itemModels().withExistingParent(name,modLoc("block/reinforced_custom_post_inventory_quark"))
                    .texture("texture", texture);
        }else {
            itemModels().withExistingParent(name, modLoc("block/"+name));
        }
    }

    private void reinforcedEncasedShaft(SCBEBlockModelData data) {
        String name = data.name();
        Block block = data.block().get();

        // 方块模型：单一模型，纹理原样透传（casing / opening 等），不经过 resolveTextureSet
        BlockModelBuilder blockModel = models().getBuilder(name)
                .parent(new UncheckedModelFile(data.parentModel()));
        if (data.renderType() != null && !data.renderType().isEmpty()) {
            blockModel.renderType(data.renderType());
        }
        data.textures().forEach(blockModel::texture);

        // blockstate：三轴共用同一个模型，靠 x/y 旋转区分，uvlock=true
        getVariantBuilder(block)
                .partialState().with(BlockStateProperties.AXIS, Direction.Axis.X)
                .modelForState().modelFile(blockModel).uvLock(true).rotationX(90).rotationY(90).addModel()
                .partialState().with(BlockStateProperties.AXIS, Direction.Axis.Y)
                .modelForState().modelFile(blockModel).uvLock(true).addModel()
                .partialState().with(BlockStateProperties.AXIS, Direction.Axis.Z)
                .modelForState().modelFile(blockModel).uvLock(true).rotationX(90).rotationY(180).addModel();

        // 物品模型：支持自定义 parent + 纹理
        SCBEBlockModelData item = data.itemModel();
        if (item != null) {
            ItemModelBuilder itemBuilder = itemModels().getBuilder(name)
                    .parent(new UncheckedModelFile(item.parentModel()));
            item.textures().forEach(itemBuilder::texture);
        } else {
            itemModels().withExistingParent(name, modLoc("block/" + name));
        }
    }

    /**
     * 读取方块最终纹理映射。
     * 流程：blockstates/<id>.json -> 取第一个 model -> 沿 parent 链合并 textures。
     */
    private Map<String, ResourceLocation> readBlockTextures(ResourceLocation blockId) {
        JsonObject blockstate = readJson(ResourceLocation.tryBuild(
                blockId.getNamespace(), blockId.getPath()),"blockstates");
        if (blockstate == null) return Map.of();

        String modelRef = extractFirstModelRef(blockstate);
        if (modelRef == null) return Map.of();

        ResourceLocation modelLoc = ResourceLocation.parse(modelRef);
        return collectModelTextures(modelLoc, 0);
    }

    /** 用 ExistingFileHelper 打开 JSON，路径为 assets/<ns>/<path>.json。 */
    private JsonObject readJson(ResourceLocation loc,String preFix) {
        try {
            Resource resource = existingFileHelper.getResource(loc, PackType.CLIENT_RESOURCES, ".json", preFix);
            try (Reader reader = resource.openAsReader()) {
                return GSON.fromJson(reader, JsonObject.class);
            } catch (IOException e) {
                return null;
            }
        }catch (FileNotFoundException e) {
            return null;
        }
    }

    /** 递归读取模型及其所有 parent 的 textures，子模型覆盖父模型。 */
    private Map<String, ResourceLocation> collectModelTextures(ResourceLocation modelLoc, int depth) {
        if (depth > 16) return Map.of();

        JsonObject model = readJson(ResourceLocation.tryBuild(
                modelLoc.getNamespace(), modelLoc.getPath()),"models");
        if (model == null) return Map.of();

        Map<String, ResourceLocation> result = new HashMap<>();

        if (model.has("parent")) {
            ResourceLocation parentLoc = ResourceLocation.parse(model.get("parent").getAsString());
            result.putAll(collectModelTextures(parentLoc, depth + 1));
        }

        if (model.has("textures")) {
            JsonObject tex = model.getAsJsonObject("textures");
            for (Map.Entry<String, JsonElement> e : tex.entrySet()) {
                String raw = e.getValue().getAsString();
                if (raw.startsWith("#")) continue; // 纹理间引用，父模型里已有直接值
                result.put(e.getKey(), ResourceLocation.parse(raw));
            }
        }
        return result;
    }

// ---------- JSON 结构解析 ----------

    private static String extractFirstModelRef(JsonObject blockstate) {
        if (blockstate.has("variants")) {
            for (Map.Entry<String, JsonElement> e : blockstate.getAsJsonObject("variants").entrySet()) {
                String ref = extractModelRef(e.getValue());
                if (ref != null) return ref;
            }
        }
        if (blockstate.has("multipart")) {
            for (JsonElement e : blockstate.getAsJsonArray("multipart")) {
                if (e.isJsonObject() && e.getAsJsonObject().has("apply")) {
                    String ref = extractModelRef(e.getAsJsonObject().get("apply"));
                    if (ref != null) return ref;
                }
            }
        }
        return null;
    }

    private static String extractModelRef(JsonElement e) {
        if (e.isJsonArray()) {
            for (JsonElement c : e.getAsJsonArray()) {
                String r = extractModelRef(c);
                if (r != null) return r;
            }
            return null;
        }
        if (e.isJsonObject() && e.getAsJsonObject().has("model")) {
            return e.getAsJsonObject().get("model").getAsString();
        }
        return null;
    }

    /** 兜底纹理：block/<path> */
    private static ResourceLocation fallbackTexture(ResourceLocation blockId) {
        return ResourceLocation.tryBuild(blockId.getNamespace(), "block/" + blockId.getPath());
    }

    @SafeVarargs
    private static <T> T firstNonNull(T... values) {
        for (T v : values) if (v != null) return v;
        return null;
    }

    private static ResourceLocation firstValue(Map<String, ResourceLocation> map) {
        return map.values().stream().findFirst().orElse(null);
    }
}