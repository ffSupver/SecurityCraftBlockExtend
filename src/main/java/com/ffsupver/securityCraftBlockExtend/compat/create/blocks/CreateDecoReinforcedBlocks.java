package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockLootData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockTagData;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.CreateDecoMod;
import com.github.talrey.createdeco.ItemRegistry;
import com.github.talrey.createdeco.blocks.CageLampBlock;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.connected.CatwalkCTBehaviour;
import com.github.talrey.createdeco.items.CatwalkBlockItem;
import com.github.talrey.createdeco.items.CatwalkStairBlockItem;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.foundation.block.connected.*;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedGlassBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPaneBlock;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelBuilder;

import java.util.*;
import java.util.function.Supplier;

import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.registerReinforcedWindow;
import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateReinforcedBlocks.registerReinforcedWindowPane;

public class CreateDecoReinforcedBlocks {
    private static final CreateRegistrate REGISTRATE = CreateReinforcedBlocks.REGISTRATE;

    public static final Map<String, CTSpriteShiftEntry> REINFORCED_CATWALK_TOPS = new HashMap<>();
    public static final Map<String, BlockEntry<ReinforcedCatwalkBlock>> REINFORCED_CATWALKS = new HashMap<>();
    public static final Map<String, BlockEntry<ReinforcedCatwalkRailingBlock>> REINFORCED_CATWALK_RAILINGS = new HashMap<>();
    public static final Map<String, BlockEntry<ReinforcedCatwalkStairBlock>> REINFORCED_CATWALK_STAIRS = new HashMap<>();
    public static final Map<String, BlockEntry<ReinforcedGlassBlock>> REINFORCED_WINDOWS = new HashMap<>();
    public static final Map<String, BlockEntry<ReinforcedPaneBlock>> REINFORCED_WINDOW_PANES = new HashMap<>();
    public static final Map<String, Map<DyeColor,BlockEntry<ReinforcedCageLampBlock>>> REINFORCED_CAGE_LAMPS = new HashMap<>();
    static {
        List<String> metals = new ArrayList<>(ItemRegistry.METAL_TYPES.keySet());
        for (String metal : metals) {
            String regName = metal.toLowerCase(Locale.ROOT).replace(" ", "_");
            ResourceLocation src = SecurityCraftBlockExtend.asResource(
                    "block/palettes/catwalks/reinforced_" + regName + "_catwalk");
            ResourceLocation target = SecurityCraftBlockExtend.asResource(
                    "block/palettes/catwalks/reinforced_" + regName + "_catwalk_connected");
            REINFORCED_CATWALK_TOPS.put(
                    metal,
                    CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL, src, target));
        }

        metals.forEach(CreateDecoReinforcedBlocks::registerReinforcedCatwalk);
        metals.forEach(CreateDecoReinforcedBlocks::registerReinforcedCatwalkRailing);
        metals.forEach(CreateDecoReinforcedBlocks::registerReinforcedCatwalkStairs);
        metals.forEach(m->registerReinforcedCageLamp(m,BlockRegistry.GREEN_CAGE_LAMPS,DyeColor.GREEN));
        metals.forEach(m->registerReinforcedCageLamp(m,BlockRegistry.YELLOW_CAGE_LAMPS,DyeColor.YELLOW));
        metals.forEach(m->registerReinforcedCageLamp(m,BlockRegistry.RED_CAGE_LAMPS,DyeColor.RED));
        metals.forEach(m->registerReinforcedCageLamp(m,BlockRegistry.BLUE_CAGE_LAMPS,DyeColor.BLUE));

        registerDecoReinforcedWindow(BlockRegistry.ANDESITE_WINDOW, "andesite");
        registerDecoReinforcedWindow(BlockRegistry.COPPER_WINDOW, "copper");
        registerDecoReinforcedWindow(BlockRegistry.IRON_WINDOW, "iron");
        registerDecoReinforcedWindow(BlockRegistry.INDUSTRIAL_IRON_WINDOW, "industrial_iron");
        registerDecoReinforcedWindow(BlockRegistry.BRASS_WINDOW, "brass");
        registerDecoReinforcedWindow(BlockRegistry.ZINC_WINDOW, "zinc");
        registerDecoReinforcedWindowPane(BlockRegistry.ANDESITE_WINDOW_PANE, "andesite");
        registerDecoReinforcedWindowPane(BlockRegistry.COPPER_WINDOW_PANE, "copper");
        registerDecoReinforcedWindowPane(BlockRegistry.IRON_WINDOW_PANE, "iron");
        registerDecoReinforcedWindowPane(BlockRegistry.INDUSTRIAL_IRON_WINDOW_PANE, "industrial_iron");
        registerDecoReinforcedWindowPane(BlockRegistry.BRASS_WINDOW_PANE, "brass");
        registerDecoReinforcedWindowPane(BlockRegistry.ZINC_WINDOW_PANE, "zinc");
    }
    public static void register(){}
    private static void registerReinforcedCageLamp(String metal, Map<String,BlockEntry<CageLampBlock>> cageLamp, DyeColor color){
        ResourceLocation reinforcedCageLampModelId    = SecurityCraftBlockExtend.asResource("block/reinforced_cage_lamp");
        String reinforcedLampName = reinforcedRegName(color.getName() + "_" + metal, "lamp");

        BlockEntry<CageLampBlock> originalLampEntry = cageLamp.get(metal);
        BlockEntry<ReinforcedCageLampBlock> reinforcedLampEntry = REGISTRATE
                .block(reinforcedLampName, p -> new ReinforcedCageLampBlock(p, originalLampEntry))
                .initialProperties(originalLampEntry)
                .properties(p -> p.explosionResistance(Float.MAX_VALUE))
                .setData(ProviderType.LOOT,      NonNullBiConsumer.noop())
                .setData(ProviderType.LANG,      NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCK_TAGS, NonNullBiConsumer.noop())
                .blockstate((ctx,prov) -> {
                    String reinforcedLampNameOff = reinforcedLampName + "off";
                    String lightTexture = switch (color){
                        case BLUE -> "block/palettes/cage_lamp/light_soul";
                        case RED -> "block/palettes/cage_lamp/light_redstone";
                        case YELLOW -> "block/palettes/cage_lamp/light_default";
                        default -> "block/palettes/cage_lamp/light_green"; // Green
                    };
                    ResourceLocation cageTexture = CreateDecoMod.id("block/palettes/cage_lamp/" + metalName(metal) + "_lamp");

                    // ---- 亮灯模型 ----
                    ModelBuilder<BlockModelBuilder> on = prov.models().withExistingParent(reinforcedLampName, reinforcedCageLampModelId)
                            .texture("lamp", CreateDecoMod.id(lightTexture))
                            .texture("cage", cageTexture)
                            .texture("particle", cageTexture)
                            .renderType("cutout_mipped");

                    // ---- 熄灭模型 ----
                    ModelBuilder<BlockModelBuilder> off = prov.models().withExistingParent(reinforcedLampNameOff, reinforcedCageLampModelId)
                            .texture("lamp", CreateDecoMod.id(lightTexture + "_off"))
                            .texture("cage", cageTexture)
                            .texture("particle", cageTexture)
                            .renderType("cutout_mipped");

                    // ---- 变体：facing × inverted × lit × waterlogged ----
                    prov.getVariantBuilder(ctx.get()).forAllStates(state -> {
                        Direction facing = state.getValue(BlockStateProperties.FACING);
                        boolean   lit    = state.getValue(BlockStateProperties.LIT);

                        int xRot, yRot;
                        switch (facing) {
                            case UP    -> { xRot = 0;   yRot = 0;   }
                            case DOWN  -> { xRot = 180; yRot = 0;   }
                            case NORTH -> { xRot = 90;  yRot = 0;   }
                            case SOUTH -> { xRot = 90;  yRot = 180; }
                            case EAST  -> { xRot = 90;  yRot = 90;  }
                            case WEST  -> { xRot = 90;  yRot = -90; }
                            default    -> { xRot = 0;   yRot = 0;   }
                        }

                        return ConfiguredModel.builder()
                                .modelFile(prov.models().getExistingFile(lit ? on.getLocation() : off.getLocation()))
                                .rotationX(xRot)
                                .rotationY(yRot)
                                .build();
                    });
                })
                .item()
                .build()
                .register();

        SCBEBlocks.registerReinforcedBlockMapping(reinforcedLampEntry,reinforcedLampEntry);
        SCBEBlocks.registerReinforcedTintBlock(reinforcedLampEntry);

        REINFORCED_CAGE_LAMPS.putIfAbsent(metalName(metal), new HashMap<>());
        REINFORCED_CAGE_LAMPS.get(metalName(metal)).put(color, reinforcedLampEntry);
    }
    private static void registerDecoReinforcedWindow(Supplier<WindowBlock> windowBlock,String metalN){
        String regName = "reinforced_" + metalN + "_window_deco";

        // 1. 定义纹理路径
        ResourceLocation sideTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window"
        );
        ResourceLocation sideConnectTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window_connected"
        );
        ResourceLocation endTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window_end"
        );

        // 2. 为强化窗户构造专用的 CT 映射
        CTSpriteShiftEntry ctShift = CTSpriteShifter.getCT(
                AllCTTypes.VERTICAL,
                sideTexture,
                sideConnectTexture
        );

        // 3. 调用你的注册方法
        BlockEntry<ReinforcedGlassBlock> reinforcedWindow = registerReinforcedWindow(
                regName,
                sideTexture,
                windowBlock::get,
                sideTexture,
                "minecraft:cutout_mipped",
                () -> new HorizontalCTBehaviour(ctShift)
        );

        REINFORCED_WINDOWS.put(metalN, reinforcedWindow);
    }
    private static void registerDecoReinforcedWindowPane(Supplier<ConnectedGlassPaneBlock> windowPaneBlock, String metalN){
        String regName = "reinforced_" + metalN + "_window_pane_deco";

        // 1. 定义纹理路径
        ResourceLocation sideTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window"
        );
        ResourceLocation sideConnectTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window_connected"
        );
        ResourceLocation endTexture = CreateDecoMod.id(
                "block/palettes/windows/" + metalN + "_window_end"
        );

        // 2. 为强化窗户构造专用的 CT 映射
        CTSpriteShiftEntry ctShift = CTSpriteShifter.getCT(
                AllCTTypes.VERTICAL,
                sideTexture,
                sideConnectTexture
        );

        // 3. 调用你的注册方法
        BlockEntry<ReinforcedPaneBlock> reinforcedWindow = registerReinforcedWindowPane(
                regName,
                sideTexture,
                windowPaneBlock::get,
                endTexture,
                "minecraft:cutout_mipped",
                () -> new GlassPaneCTBehaviour(ctShift)
        );

        REINFORCED_WINDOW_PANES.put(metalN, reinforcedWindow);
    }
    private static void registerReinforcedCatwalk(String metal) {
        String regName = reinforcedRegName(metal, "catwalk");
        ResourceLocation texture = catwalkTex(metal, "catwalk");
        ResourceLocation model   = SecurityCraftBlockExtend.asResource("block/" + regName);

        BlockEntry<CatwalkBlock> vanilla = BlockRegistry.CATWALKS.get(metal);

        BlockEntry<ReinforcedCatwalkBlock> entry = baseCatwalkBlock(regName,
                p -> new ReinforcedCatwalkBlock(p, vanilla.get()))
                .blockstate((ctx, prov) -> {
                    prov.models()
                            .withExistingParent(ctx.getName(), CreateDecoMod.id("block/catwalk_top"))
                            .texture("2", texture)
                            .texture("particle", texture)
                            .renderType("cutout_mipped");
                    prov.getVariantBuilder(ctx.get()).forAllStates(state ->
                            ConfiguredModel.builder()
                                    .modelFile(prov.models().getExistingFile(model))
                                    .build());
                })
                .item(CatwalkBlockItem::new)
                .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(),
                                ResourceLocation.tryBuild(ResourceLocation.DEFAULT_NAMESPACE,
                                        "block/template_trapdoor_bottom"))
                        .texture("texture", texture))
                .build()
                .onRegister(CreateRegistrate.connectedTextures(
                        () -> new CatwalkCTBehaviour(REINFORCED_CATWALK_TOPS.get(metal))))
                .register();

        finishCatwalkBlock(entry,entry, metal, REINFORCED_CATWALKS);
    }

    private static void registerReinforcedCatwalkRailing(String metal) {
        String regName = reinforcedRegName(metal, "catwalk_railing");
        ResourceLocation texture = catwalkTex(metal, "catwalk_rail");
        ResourceLocation model   = SecurityCraftBlockExtend.asResource("block/" + regName);

        BlockEntry<CatwalkRailingBlock> vanilla = BlockRegistry.CATWALK_RAILINGS.get(metal);

        BlockEntry<ReinforcedCatwalkRailingBlock> entry = baseCatwalkBlock(regName,
                p -> new ReinforcedCatwalkRailingBlock(p, vanilla.get()))
                .blockstate((ctx, prov) -> {
                    prov.models()
                            .withExistingParent(ctx.getName(), CreateDecoMod.id("block/catwalk_rail"))
                            .texture("3", texture)
                            .texture("particle", texture)
                            .renderType("translucent");

                    var multipart = prov.getMultipartBuilder(ctx.get());
                    for (Direction dir : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
                        int y = switch (dir) {
                            case NORTH -> 90;
                            case SOUTH -> -90;
                            case EAST  -> 180;
                            default    -> 0; // WEST
                        };
                        multipart.part()
                                .modelFile(prov.models().getExistingFile(model))
                                .rotationY(y)
                                .addModel()
                                .condition(CatwalkRailingBlock.fromDirection(dir), true)
                                .end();
                    }
                })
                .item(ReinforcedRailingBlockItem::new)
                .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(),
                                CreateDecoMod.id("block/catwalk_rail"))
                        .texture("3", texture)
                        .texture("particle", texture))
                .build()
                .register();

        finishCatwalkBlock(entry,entry, metal, REINFORCED_CATWALK_RAILINGS);
    }

    private static void registerReinforcedCatwalkStairs(String metal) {
        String regName = reinforcedRegName(metal, "catwalk_stairs");
        ResourceLocation stairsTexture  = catwalkTex(metal, "catwalk_stairs");
        ResourceLocation railingTexture = catwalkTex(metal, "catwalk_rail");

        ResourceLocation model           = SecurityCraftBlockExtend.asResource("block/" + regName);
        ResourceLocation modelRailLeft   = SecurityCraftBlockExtend.asResource("block/" + regName + "_rail_left");
        ResourceLocation modelRailRight  = SecurityCraftBlockExtend.asResource("block/" + regName + "_rail_right");

        BlockEntry<CatwalkStairBlock> vanilla = BlockRegistry.CATWALK_STAIRS.get(metal);

        BlockEntry<ReinforcedCatwalkStairBlock> entry = baseCatwalkBlock(regName,
                p -> new ReinforcedCatwalkStairBlock(p, vanilla.get(), "reinforced_" + metal))
                .blockstate((ctx, prov) -> {
                    prov.models()
                            .withExistingParent(ctx.getName(), CreateDecoMod.id("block/catwalk_stairs"))
                            .texture("2", railingTexture)
                            .texture("3", stairsTexture)
                            .texture("particle", railingTexture)
                            .renderType("translucent");
                    prov.models()
                            .withExistingParent(ctx.getName() + "_rail_left",
                                    CreateDecoMod.id("block/catwalk_stairs_rail_left"))
                            .texture("2", railingTexture)
                            .renderType("translucent");
                    prov.models()
                            .withExistingParent(ctx.getName() + "_rail_right",
                                    CreateDecoMod.id("block/catwalk_stairs_rail_right"))
                            .texture("2", railingTexture)
                            .renderType("translucent");

                    var multipart = prov.getMultipartBuilder(ctx.get());
                    for (Direction dir : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
                        int y = switch (dir) {
                            case NORTH -> 0;
                            case EAST  -> 90;
                            case SOUTH -> 180;
                            default    -> 270; // WEST
                        };
                        multipart.part()
                                .modelFile(prov.models().getExistingFile(model))
                                .rotationY(y).addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .end();
                        multipart.part()
                                .modelFile(prov.models().getExistingFile(modelRailLeft))
                                .rotationY(y).addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .condition(CatwalkStairBlock.RAILING_LEFT, true)
                                .end();
                        multipart.part()
                                .modelFile(prov.models().getExistingFile(modelRailRight))
                                .rotationY(y).addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .condition(CatwalkStairBlock.RAILING_RIGHT, true)
                                .end();
                    }
                })
                .item(CatwalkStairBlockItem::new)
                .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), model))
                .build()
                .register();

        finishCatwalkBlock(entry,entry, metal, REINFORCED_CATWALK_STAIRS);
    }

    public static List<SCBEBlockLootData> getBlockLootData() {
        List<SCBEBlockLootData> blockLootData = new ArrayList<>();
        CreateDecoReinforcedBlocks.REINFORCED_CATWALKS.values().forEach(
                entry -> blockLootData.add(SCBEBlockLootData.dropSelf(entry))
        );
        CreateDecoReinforcedBlocks.REINFORCED_CATWALK_RAILINGS.values().forEach(
                entry -> blockLootData.add(new SCBEBlockLootData(entry,SCBEBlockLootData.BlockLootType.CREATEDECO_CATWALK_RAILING))
        );
        CreateDecoReinforcedBlocks.REINFORCED_CATWALK_STAIRS.values().forEach(
                entry -> blockLootData.add(new SCBEBlockLootData(entry,SCBEBlockLootData.BlockLootType.CREATEDECO_CATWALK_STAIRS))
        );
        REINFORCED_CAGE_LAMPS.forEach((m,map)->{
            map.forEach((c,reg)->{
                blockLootData.add(SCBEBlockLootData.dropSelf(reg));
            });
        });
        return blockLootData;
    }

    public static List<SCBEBlockTagData> getBlockTagData() {
        List<SCBEBlockTagData> blockTagData = new ArrayList<>();
        CreateDecoReinforcedBlocks.REINFORCED_CATWALKS.values().forEach(
                entry -> blockTagData.add(
                        new SCBEBlockTagData.Builder(entry)
                                .pickaxe()
                                .add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
                                .reinforced()
                                .build()
                )
        );
        CreateDecoReinforcedBlocks.REINFORCED_CATWALK_RAILINGS.values().forEach(
                entry -> blockTagData.add(
                        new SCBEBlockTagData.Builder(entry)
                                .pickaxe()
                                .add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
                                .reinforced()
                                .build()
                )
        );
        CreateDecoReinforcedBlocks.REINFORCED_CATWALK_STAIRS.values().forEach(
                entry -> blockTagData.add(
                        new SCBEBlockTagData.Builder(entry)
                                .pickaxe()
                                .add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
                                .reinforced()
                                .build()
                )
        );
        REINFORCED_CAGE_LAMPS.forEach((m,map)->{
            map.forEach((c,reg)->{
                blockTagData.add(new SCBEBlockTagData.Builder(reg).reinforced().build());
            });
        });
        return blockTagData;
    }

    public static List<Supplier<ItemLike>> getCreativeTabItems(){
        List<Supplier<ItemLike>> items = new ArrayList<>();
        REINFORCED_CATWALKS.values().forEach(e -> items.add(e::get));
        REINFORCED_CATWALK_RAILINGS.values().forEach(e -> items.add(e::get));
        REINFORCED_CATWALK_STAIRS.values().forEach(e -> items.add(e::get));
        REINFORCED_CAGE_LAMPS.forEach((color, entry) -> entry.values().forEach(e -> items.add(e::get)));
        return items;
    }

    /**
     * 通过楼梯方块反查它对应的强化栏杆方块。
     * 依赖 CreateDecoReinforcedBlocks 的静态注册表（此时已完成初始化）。
     */
    public static Block findRailingForStairs(Block stairsBlock) {
        for (Map.Entry<String, BlockEntry<ReinforcedCatwalkStairBlock>> e : REINFORCED_CATWALK_STAIRS.entrySet()) {
            if (e.getValue().get() == stairsBlock) {
                return REINFORCED_CATWALK_RAILINGS.get(e.getKey()).get();
            }
        }
        throw new IllegalStateException(
                "No matching reinforced catwalk railing for stairs block: " + stairsBlock);
    }

    /** metal -> 注册名中使用的下划线小写串 */
    private static String metalName(String metal) {
        return metal.toLowerCase(Locale.ROOT).replace(" ", "_");
    }

    /** reinforced_<metal>_<suffix> */
    private static String reinforcedRegName(String metal, String suffix) {
        return "reinforced_" + metalName(metal) + "_" + suffix;
    }

    /** block/palettes/catwalks/reinforced_<metal>_<suffix> 纹理路径 */
    private static ResourceLocation catwalkTex(String metal, String suffix) {
        return SecurityCraftBlockExtend.asResource(
                "block/palettes/catwalks/reinforced_" + metalName(metal) + "_" + suffix);
    }

    /** 通用的注册前段：block(regName, factory) + properties + 三个 noop data */
    private static <B extends Block> BlockBuilder<B, CreateRegistrate> baseCatwalkBlock(
            String regName,
            NonNullFunction<BlockBehaviour.Properties, B> factory) {
        return REGISTRATE.block(regName, factory)
                .properties(props -> props
                        .strength(5.0F, Float.MAX_VALUE)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .sound(SoundType.NETHERITE_BLOCK))
                .setData(ProviderType.LOOT,      NonNullBiConsumer.noop())
                .setData(ProviderType.LANG,      NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCK_TAGS, NonNullBiConsumer.noop());
    }
    /** 收尾：方块映射 + 放入对应 Map */
    private static <B extends Block,R extends IReinforcedBlock> void finishCatwalkBlock(Supplier<R> reinforced, BlockEntry<B> entry, String metal, Map<String, BlockEntry<B>> map) {
        SCBEBlocks.registerReinforcedBlockMapping(reinforced, entry);
        map.put(metal, entry);
    }
}
