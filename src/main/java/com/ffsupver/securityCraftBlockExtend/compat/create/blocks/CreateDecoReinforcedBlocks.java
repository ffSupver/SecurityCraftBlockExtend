package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockLootData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockTagData;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.github.talrey.createdeco.BlockRegistry;
import com.github.talrey.createdeco.CreateDecoMod;
import com.github.talrey.createdeco.ItemRegistry;
import com.github.talrey.createdeco.blocks.CatwalkBlock;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import com.github.talrey.createdeco.connected.CatwalkCTBehaviour;
import com.github.talrey.createdeco.items.CatwalkBlockItem;
import com.github.talrey.createdeco.items.CatwalkStairBlockItem;
import com.github.talrey.createdeco.items.RailingBlockItem;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.decoration.palettes.ConnectedGlassPaneBlock;
import com.simibubi.create.content.decoration.palettes.WindowBlock;
import com.simibubi.create.foundation.block.connected.*;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedGlassBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedPaneBlock;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.ConfiguredModel;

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
        String regName = "reinforced_" + metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk";
        ResourceLocation catwalkTexture = SecurityCraftBlockExtend.asResource(
                "block/palettes/catwalks/reinforced_" + metal.toLowerCase(Locale.ROOT).replace(" ", "_") + "_catwalk");
        ResourceLocation catwalkModel = SecurityCraftBlockExtend.asResource("block/" + regName);

        BlockEntry<CatwalkBlock> vanillaCatwalk = BlockRegistry.CATWALKS.get(metal);

        BlockEntry<ReinforcedCatwalkBlock> entry = REGISTRATE
                .block(regName, p -> new ReinforcedCatwalkBlock(
                        p, vanillaCatwalk.get()))
                .properties(props -> props
                        .strength(5.0F, Float.MAX_VALUE)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .sound(SoundType.NETHERITE_BLOCK))
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .setData(ProviderType.LANG,NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCK_TAGS, NonNullBiConsumer.noop())
                .blockstate((ctx, prov) -> {
                    ResourceLocation parent = CreateDecoMod.id("block/catwalk_top");
                    prov.models()
                            .withExistingParent(ctx.getName(), parent)
                            .texture("2", catwalkTexture)
                            .texture("particle", catwalkTexture)
                            .renderType("cutout_mipped");
                    prov.getVariantBuilder(ctx.get()).forAllStates(state ->
                            ConfiguredModel.builder()
                                    .modelFile(prov.models().getExistingFile(catwalkModel))
                                    .build());
                })
                .item(CatwalkBlockItem::new).properties((p) -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(
                        ctx.getName(), ResourceLocation.tryBuild(ResourceLocation.DEFAULT_NAMESPACE, "block/template_trapdoor_bottom"))
                        .texture("texture",catwalkTexture)
                )
                .build()
                .onRegister(CreateRegistrate.connectedTextures(
                        () -> new CatwalkCTBehaviour(REINFORCED_CATWALK_TOPS.get(metal))
                ))
                .register();

        SCBEBlocks.registerReinforcedBlockMapping(entry,entry);

        REINFORCED_CATWALKS.put(metal, entry);
    }

    private static void registerReinforcedCatwalkRailing(String metal) {
        String metalName = metal.toLowerCase(Locale.ROOT).replace(" ", "_");
        String regName = "reinforced_" + metalName + "_catwalk_railing";

        ResourceLocation railingTexture = SecurityCraftBlockExtend.asResource(
                "block/palettes/catwalks/reinforced_" + metalName + "_catwalk_rail");
        ResourceLocation railingModel = SecurityCraftBlockExtend.asResource("block/" + regName);

        BlockEntry<CatwalkRailingBlock> vanillaRailing = BlockRegistry.CATWALK_RAILINGS.get(metal);

        BlockEntry<ReinforcedCatwalkRailingBlock> entry = REGISTRATE
                .block(regName, p -> new ReinforcedCatwalkRailingBlock(
                        p, vanillaRailing.get()))
                .properties(props -> props
                        .strength(5.0F, Float.MAX_VALUE)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .sound(SoundType.NETHERITE_BLOCK))
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCK_TAGS, NonNullBiConsumer.noop())
                .blockstate((ctx, prov) -> {
                    ResourceLocation parent = CreateDecoMod.id( "block/catwalk_rail");
                    prov.models()
                            .withExistingParent(ctx.getName(), parent)
                            .texture("3", railingTexture)
                            .texture("particle", railingTexture)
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
                                .modelFile(prov.models().getExistingFile(railingModel))
                                .rotationY(y)
                                .addModel()
                                .condition(CatwalkRailingBlock.fromDirection(dir), true)
                                .end();
                    }
                })
                .item(RailingBlockItem::new)
                .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(
                                ctx.getName(), ResourceLocation.tryBuild("createdeco", "block/catwalk_rail"))
                        .texture("3", railingTexture)
                        .texture("particle", railingTexture))
                .build()
                .register();

        SCBEBlocks.registerReinforcedBlockMapping(entry, entry);

        REINFORCED_CATWALK_RAILINGS.put(metal, entry);
    }

    private static void registerReinforcedCatwalkStairs(String metal) {
        String metalName = metal.toLowerCase(Locale.ROOT).replace(" ", "_");
        String regName = "reinforced_" + metalName + "_catwalk_stairs";

        ResourceLocation stairsTexture = SecurityCraftBlockExtend.asResource(
                "block/palettes/catwalks/reinforced_" + metalName + "_catwalk_stairs");
        ResourceLocation railingTexture = SecurityCraftBlockExtend.asResource(
                "block/palettes/catwalks/reinforced_" + metalName + "_catwalk_rail");
        ResourceLocation stairsModel = SecurityCraftBlockExtend.asResource("block/" + regName);
        ResourceLocation stairsRailLeftM  = SecurityCraftBlockExtend.asResource("block/" + regName + "_rail_left");
        ResourceLocation stairsRailRightM = SecurityCraftBlockExtend.asResource("block/" + regName + "_rail_right");


        BlockEntry<CatwalkStairBlock> vanillaStairs = BlockRegistry.CATWALK_STAIRS.get(metal);

        BlockEntry<ReinforcedCatwalkStairBlock> entry = REGISTRATE
                .block(regName, p -> new ReinforcedCatwalkStairBlock(
                        p, vanillaStairs.get(),metal))
                .properties(props -> props
                        .strength(5.0F, Float.MAX_VALUE)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .sound(SoundType.NETHERITE_BLOCK))
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop())
                .setData(ProviderType.LANG, NonNullBiConsumer.noop())
                .setData(ProviderType.BLOCK_TAGS, NonNullBiConsumer.noop())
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
                                .modelFile(prov.models().getExistingFile(stairsModel))
                                .rotationY(y)
                                .addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .end();

                        multipart.part()
                                .modelFile(prov.models().getExistingFile(stairsRailLeftM))
                                .rotationY(y)
                                .addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .condition(CatwalkStairBlock.RAILING_LEFT, true)
                                .end();

                        multipart.part()
                                .modelFile(prov.models().getExistingFile(stairsRailRightM))
                                .rotationY(y)
                                .addModel()
                                .condition(BlockStateProperties.HORIZONTAL_FACING, dir)
                                .condition(CatwalkStairBlock.RAILING_RIGHT, true)
                                .end();
                    }
                })
                .item(CatwalkStairBlockItem::new)
                .properties(p -> metal.equals("Netherite") ? p.fireResistant() : p)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), stairsModel))
                .build()
                .register();

        SCBEBlocks.registerReinforcedBlockMapping(entry, entry);

        REINFORCED_CATWALK_STAIRS.put(metal, entry);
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
                entry -> blockLootData.add(SCBEBlockLootData.dropSelf(entry))
        );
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
        return blockTagData;
    }

    public static List<Supplier<ItemLike>> getCreativeTabItems(){
        List<Supplier<ItemLike>> items = new ArrayList<>();
        REINFORCED_CATWALKS.values().forEach(e -> items.add(e::get));
        REINFORCED_CATWALK_RAILINGS.values().forEach(e -> items.add(e::get));
        REINFORCED_CATWALK_STAIRS.values().forEach(e -> items.add(e::get));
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
}
