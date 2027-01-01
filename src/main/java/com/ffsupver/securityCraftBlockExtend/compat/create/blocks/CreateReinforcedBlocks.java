package com.ffsupver.securityCraftBlockExtend.compat.create.blocks;

import com.ffsupver.securityCraftBlockExtend.SecurityCraftBlockExtend;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.mechanicalPiston.ReinforcedMechanicalPistonBlock;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.mechanicalPiston.ReinforcedMechanicalPistonBlockEntity;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.mechanicalPiston.ReinforcedMechanicalPistonRenderer;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedCogwheelBlock.ReinforcedEncasedCogwheelBlock;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedCogwheelBlock.ReinforcedEncasedCogwheelBlockEntity;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedShaft.ReinforcedEncasedShaft;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedEncasedShaft.ReinforcedEncasedShaftEntity;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedGantryShaft.ReinforcedGantryCarriageBlock;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedGantryShaft.ReinforcedGantryCarriageBlockEntity;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedTrack.ReinforcedTrack;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedTrack.ReinforcedTrackBlockItem;
import com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedTrack.ReinforcedTrackEntity;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockLootData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockModelData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockTagData;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.AllTags;
import com.simibubi.create.Create;
import com.simibubi.create.api.stress.BlockStressValues;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageRenderer;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageVisual;
import com.simibubi.create.content.decoration.RoofBlockCTBehaviour;
import com.simibubi.create.content.decoration.encasing.CasingBlock;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.decoration.encasing.EncasingRegistry;
import com.simibubi.create.content.decoration.palettes.*;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.*;
import com.simibubi.create.content.trains.track.TrackRenderer;
import com.simibubi.create.content.trains.track.TrackVisual;
import com.simibubi.create.foundation.block.CopperBlockSet;
import com.simibubi.create.foundation.block.connected.*;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.BlockBuilder;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.createmod.catnip.data.Couple;
import net.geforcemods.securitycraft.SCTags;
import net.geforcemods.securitycraft.blocks.reinforced.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.*;
import java.util.function.*;

import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.reinforcedTrack.ReinforcedTrack.REINFORCED_TRACK_MATERIAL;
import static com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockModelData.BlockType.*;
import static com.simibubi.create.content.decoration.palettes.PaletteBlockPattern.LAYERED;
import static com.simibubi.create.foundation.block.CopperBlockSet.getWeatherStatePrefix;
import static com.simibubi.create.foundation.data.CreateRegistrate.casingConnectivity;
import static com.simibubi.create.foundation.data.CreateRegistrate.connectedTextures;

public class CreateReinforcedBlocks {
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(SecurityCraftBlockExtend.MODID);
    public static List<SCBEBlockLootData> blockLootData = new ArrayList<>();
    public static List<SCBEBlockTagData> blockTagData = new ArrayList<>();
    public static List<SCBEBlockModelData> blockModelData = new ArrayList<>();
    public static List<Supplier<ItemLike>> creativeTabItems = new ArrayList<>();

    public static final BlockEntry<BaseReinforcedBlock> REINFORCED_BRASS_BLOCK = registerReinforcedBlock("reinforced_brass_block", AllBlocks.BRASS_BLOCK);
    public static final BlockEntry<BaseReinforcedBlock> REINFORCED_ANDESITE_ALLOY_BLOCK = registerReinforcedBlock("reinforced_andesite_alloy_block", AllBlocks.ANDESITE_ALLOY_BLOCK);
    public static final BlockEntry<BaseReinforcedBlock> REINFORCED_INDUSTRIAL_IRON_BLOCK = registerReinforcedBlock("reinforced_industrial_iron_block", AllBlocks.INDUSTRIAL_IRON_BLOCK);
    public static final BlockEntry<BaseReinforcedBlock> REINFORCED_WEATHERED_IRON_BLOCK = registerReinforcedBlock("reinforced_weathered_iron_block", AllBlocks.WEATHERED_IRON_BLOCK);

    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_FRAMED_GLASS =
            registerReinforcedGlassBlock(
                    "reinforced_framed_glass",
                    AllPaletteBlocks.FRAMED_GLASS::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new SimpleCTBehaviour(AllSpriteShifts.FRAMED_GLASS)
                            ))
            );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_HORIZONTAL_FRAMED_GLASS =
            registerReinforcedGlassBlock(
                    "reinforced_horizontal_framed_glass",
                    AllPaletteBlocks.HORIZONTAL_FRAMED_GLASS::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new HorizontalCTBehaviour(AllSpriteShifts.HORIZONTAL_FRAMED_GLASS, AllSpriteShifts.FRAMED_GLASS)
                            ))
            );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_VERTICAL_FRAMED_GLASS =
            registerReinforcedGlassBlock(
                    "reinforced_vertical_framed_glass",
                    AllPaletteBlocks.VERTICAL_FRAMED_GLASS::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new HorizontalCTBehaviour(AllSpriteShifts.VERTICAL_FRAMED_GLASS)
                            ))
            );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_TILED_GLASS =
            registerReinforcedGlassBlock(
                    "reinforced_tiled_glass",
                    AllPaletteBlocks.TILED_GLASS::get,
                    b->{}
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_FRAMED_GLASS_PANE =
            registerReinforcedPaneBlock(
                    "reinforced_framed_glass_pane",
                    AllPaletteBlocks.FRAMED_GLASS_PANE::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new GlassPaneCTBehaviour(CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL, SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass"),SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass_connected")))
                            )),
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_HORIZONTAL_FRAMED_GLASS_PANE =
            registerReinforcedPaneBlock(
                    "reinforced_horizontal_framed_glass_pane",
                    AllPaletteBlocks.HORIZONTAL_FRAMED_GLASS_PANE::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new GlassPaneCTBehaviour(CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL_KRYPPERS, SecurityCraftBlockExtend.asResource("block/reinforced_horizontal_framed_glass"),SecurityCraftBlockExtend.asResource("block/reinforced_horizontal_framed_glass_connected")))
                            )),
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_VERTICAL_FRAMED_GLASS_PANE =
            registerReinforcedPaneBlock(
                    "reinforced_vertical_framed_glass_pane",
                    AllPaletteBlocks.VERTICAL_FRAMED_GLASS_PANE::get,
                    builder -> builder
                            .onRegister(CreateRegistrate.connectedTextures(
                                    () -> new GlassPaneCTBehaviour(CTSpriteShifter.getCT(AllCTTypes.VERTICAL, SecurityCraftBlockExtend.asResource("block/reinforced_vertical_framed_glass"),SecurityCraftBlockExtend.asResource("block/reinforced_vertical_framed_glass_connected")))
                            )),
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_BRASS_BARS =
            registerReinforcedPaneBlock(
                    "reinforced_brass_bars",
                    AllBlocks.BRASS_BARS::get,
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_ANDESITE_BARS =
            registerReinforcedPaneBlock(
                    "reinforced_andesite_bars",
                    AllBlocks.ANDESITE_BARS::get,
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_COPPER_BARS =
            registerReinforcedPaneBlock(
                    "reinforced_copper_bars",
                    AllBlocks.COPPER_BARS::get,
                    false
            );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_OAK_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_oak_window_pane","oak_window",AllPaletteBlocks.OAK_WINDOW_PANE::get,ResourceLocation.parse("block/oak_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_SPRUCE_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_spruce_window_pane","spruce_window",AllPaletteBlocks.SPRUCE_WINDOW_PANE::get,ResourceLocation.parse("block/spruce_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_BIRCH_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_birch_window_pane","birch_window",AllPaletteBlocks.BIRCH_WINDOW_PANE::get,ResourceLocation.parse("block/birch_planks"),"translucent"
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_JUNGLE_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_jungle_window_pane","jungle_window",AllPaletteBlocks.JUNGLE_WINDOW_PANE::get,ResourceLocation.parse("block/jungle_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_ACACIA_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_acacia_window_pane","acacia_window",AllPaletteBlocks.ACACIA_WINDOW_PANE::get,ResourceLocation.parse("block/acacia_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_DARK_OAK_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_dark_oak_window_pane","dark_oak_window",AllPaletteBlocks.DARK_OAK_WINDOW_PANE::get,ResourceLocation.parse("block/dark_oak_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_MANGROVE_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_mangrove_window_pane","mangrove_window",AllPaletteBlocks.MANGROVE_WINDOW_PANE::get,ResourceLocation.parse("block/mangrove_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_CRIMSON_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_crimson_window_pane","crimson_window",AllPaletteBlocks.CRIMSON_WINDOW_PANE::get,ResourceLocation.parse("block/crimson_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_WARPED_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_warped_window_pane","warped_window",AllPaletteBlocks.WARPED_WINDOW_PANE::get,ResourceLocation.parse("block/warped_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_CHEERY_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_cherry_window_pane","cherry_window",AllPaletteBlocks.CHERRY_WINDOW_PANE::get,ResourceLocation.parse("block/cherry_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_BAMBOO_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_bamboo_window_pane","bamboo_window",AllPaletteBlocks.BAMBOO_WINDOW_PANE::get,ResourceLocation.parse("block/bamboo_planks")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_ORNATE_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_ornate_iron_window_pane","ornate_iron_window",AllPaletteBlocks.ORNATE_IRON_WINDOW_PANE::get,Create.asResource("block/palettes/ornate_iron_window_pane_top")
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_INDUSTRIAL_IRON_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_industrial_iron_window_pane","industrial_iron_window",
            AllPaletteBlocks.INDUSTRIAL_IRON_WINDOW_PANE::get,Create.asResource("block/palettes/industrial_iron_window_pane_top"),
            ()->AllSpriteShifts.INDUSTRIAL_IRON_WINDOW,"cutout_mipped"
    );
    public static final BlockEntry<ReinforcedPaneBlock> REINFORCED_WEATHERED_IRON_WINDOW_PANE = registerReinforcedWindowPane(
            "reinforced_weathered_iron_window_pane","weathered_iron_window",AllPaletteBlocks.WEATHERED_IRON_WINDOW_PANE::get,
            Create.asResource("block/palettes/weathered_iron_window_pane_top"),"translucent", WeatheredIronWindowPaneCTBehaviour::new
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_OAK_WINDOW = registerReinforcedWindow(
            "reinforced_oak_window","oak_window",AllPaletteBlocks.OAK_WINDOW::get,ResourceLocation.parse("block/oak_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_SPRUCE_WINDOW = registerReinforcedWindow(
            "reinforced_spruce_window","spruce_window",AllPaletteBlocks.SPRUCE_WINDOW::get,ResourceLocation.parse("block/spruce_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_BIRCH_WINDOW = registerReinforcedWindow(
            "reinforced_birch_window","birch_window",AllPaletteBlocks.BIRCH_WINDOW::get,ResourceLocation.parse("block/birch_planks"),"translucent"
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_JUNGLE_WINDOW = registerReinforcedWindow(
            "reinforced_jungle_window","jungle_window",AllPaletteBlocks.JUNGLE_WINDOW::get,ResourceLocation.parse("block/jungle_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_ACACIA_WINDOW = registerReinforcedWindow(
            "reinforced_acacia_window","acacia_window",AllPaletteBlocks.ACACIA_WINDOW::get,ResourceLocation.parse("block/acacia_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_DARK_OAK_WINDOW = registerReinforcedWindow(
            "reinforced_dark_oak_window","dark_oak_window",AllPaletteBlocks.DARK_OAK_WINDOW::get,ResourceLocation.parse("block/dark_oak_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_MANGROVE_WINDOW = registerReinforcedWindow(
            "reinforced_mangrove_window","mangrove_window",AllPaletteBlocks.MANGROVE_WINDOW::get,ResourceLocation.parse("block/mangrove_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_CRIMSON_WINDOW = registerReinforcedWindow(
            "reinforced_crimson_window","crimson_window",AllPaletteBlocks.CRIMSON_WINDOW::get,ResourceLocation.parse("block/crimson_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_WARPED_WINDOW = registerReinforcedWindow(
            "reinforced_warped_window","warped_window",AllPaletteBlocks.WARPED_WINDOW::get,ResourceLocation.parse("block/warped_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_CHERRY_WINDOW = registerReinforcedWindow(
            "reinforced_cherry_window","cherry_window",AllPaletteBlocks.CHERRY_WINDOW::get,ResourceLocation.parse("block/cherry_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_BAMBOO_WINDOW = registerReinforcedWindow(
            "reinforced_bamboo_window","bamboo_window",AllPaletteBlocks.BAMBOO_WINDOW::get,ResourceLocation.parse("block/bamboo_planks")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_ORNATE_IRON_WINDOW = registerReinforcedWindow(
            "reinforced_ornate_iron_window","ornate_iron_window",AllPaletteBlocks.ORNATE_IRON_WINDOW::get,Create.asResource("block/palettes/ornate_iron_window_end")
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_INDUSTRIAL_IRON_WINDOW = registerReinforcedWindow(
            "reinforced_industrial_iron_window","industrial_iron_window",AllPaletteBlocks.INDUSTRIAL_IRON_WINDOW::get,Create.asResource("block/palettes/industrial_iron_window_end"),
            ()->AllSpriteShifts.INDUSTRIAL_IRON_WINDOW,"cutout_mipped"
    );
    public static final BlockEntry<ReinforcedGlassBlock> REINFORCED_WEATHERED_IRON_WINDOW = registerReinforcedWindow(
            "reinforced_weathered_iron_window",Create.asResource("block/palettes/weathered_iron_window"),AllPaletteBlocks.WEATHERED_IRON_WINDOW::get,
            Set.of(
                    Create.asResource("block/palettes/weathered_iron_window_1_end"),
                    Create.asResource("block/palettes/weathered_iron_window_2_end"),
                    Create.asResource("block/palettes/weathered_iron_window_3_end"),
                    Create.asResource("block/palettes/weathered_iron_window_4_end")
            ),
            "translucent", WeatheredIronWindowCTBehaviour::new
    );

    public static final BlockEntry<ReinforcedMechanicalPistonBlock> REINFORCED_MECHANICAL_PISTON_BLOCK = REGISTRATE
            .block("reinforced_mechanical_piston",ReinforcedMechanicalPistonBlock::normal)
            .properties(p->SCBEBlocks.reinforcedCopy(AllBlocks.MECHANICAL_PISTON.get(),UnaryOperator.identity()).noOcclusion())
            .setData(ProviderType.BLOCKSTATE,NonNullBiConsumer.noop())
            .setData(ProviderType.LOOT,NonNullBiConsumer.noop())
            .setData(ProviderType.LANG,NonNullBiConsumer.noop())
            .item().setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop()) // No item model data
            .build()
            .register();
    public static final BlockEntry<ReinforcedMechanicalPistonBlock> REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK = REGISTRATE
            .block("reinforced_sticky_mechanical_piston",ReinforcedMechanicalPistonBlock::sticky)
            .properties(p->SCBEBlocks.reinforcedCopy(AllBlocks.STICKY_MECHANICAL_PISTON.get(),UnaryOperator.identity()).noOcclusion())
            .setData(ProviderType.BLOCKSTATE,NonNullBiConsumer.noop())
            .setData(ProviderType.LOOT,NonNullBiConsumer.noop())
            .setData(ProviderType.LANG,NonNullBiConsumer.noop())
            .item().setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop()) // No item model data
            .build()
            .register();
    public static final BlockEntityEntry<ReinforcedMechanicalPistonBlockEntity> REINFORCED_MECHANICAL_PISTON_BLOCK_ENTITY = REGISTRATE
            .blockEntity("reinforced_mechanical_piston",ReinforcedMechanicalPistonBlockEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, false)
            .validBlocks(REINFORCED_MECHANICAL_PISTON_BLOCK,REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK)
            .renderer(()-> ReinforcedMechanicalPistonRenderer::new)
            .register();
    public static final BlockEntry<ReinforcedTrack> REINFORCED_TRACK = REGISTRATE
            .block("reinforced_track", p->(ReinforcedTrack)REINFORCED_TRACK_MATERIAL.createBlock(SCBEBlocks.reinforcedCopySupplier(AllBlocks.TRACK::get, UnaryOperator.identity()).get()))
            .setData(ProviderType.BLOCKSTATE,NonNullBiConsumer.noop())
            .setData(ProviderType.LOOT,NonNullBiConsumer.noop())
            .setData(ProviderType.LANG,NonNullBiConsumer.noop())
            .item(ReinforcedTrackBlockItem::new).setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop()) // No item model data
            .build()
            .register();

    public static final BlockEntityEntry<ReinforcedTrackEntity> REINFORCED_TRACK_ENTITY = REGISTRATE
            .blockEntity("reinforced_track", ReinforcedTrackEntity::new)
            .visual(() -> TrackVisual::new, false)
            .validBlocks(REINFORCED_TRACK)
            .renderer(()-> TrackRenderer::new)
            .register();

    public static final BlockEntry<ReinforcedCasingBlock> REINFORCED_ANDESITE_CASING = registerReinforcedCasingBlock("reinforced_andesite_casing",AllBlocks.ANDESITE_CASING, AllSpriteShifts.ANDESITE_CASING,"block/andesite_casing");
    public static final BlockEntry<ReinforcedCasingBlock> REINFORCED_COPPER_CASING = registerReinforcedCasingBlock("reinforced_copper_casing",AllBlocks.COPPER_CASING, AllSpriteShifts.COPPER_CASING,"block/copper_casing");
    public static final BlockEntry<ReinforcedCasingBlock> REINFORCED_BRASS_CASING = registerReinforcedCasingBlock("reinforced_brass_casing",AllBlocks.BRASS_CASING, AllSpriteShifts.BRASS_CASING,"block/brass_casing");
    public static final BlockEntry<ReinforcedCasingBlock> REINFORCED_RAILWAY_CASING = registerReinforcedCasingBlock("reinforced_railway_casing",AllBlocks.RAILWAY_CASING, AllSpriteShifts.RAILWAY_CASING,"block/railway_casing");
    public static final BlockEntry<ReinforcedEncasedShaft> REINFORCED_ANDESITE_ENCASED_SHAFT = registerReinforcedEncasedShaftBlock("reinforced_andesite_encased_shaft",REINFORCED_ANDESITE_CASING,AllBlocks.ANDESITE_ENCASED_SHAFT, AllSpriteShifts.ANDESITE_CASING,"block/andesite_casing","block/gearbox");
    public static final BlockEntry<ReinforcedEncasedShaft> REINFORCED_BRASS_ENCASED_SHAFT = registerReinforcedEncasedShaftBlock("reinforced_brass_encased_shaft",REINFORCED_BRASS_CASING,AllBlocks.BRASS_ENCASED_SHAFT, AllSpriteShifts.BRASS_CASING,"block/brass_casing","block/gearbox");
    public static final BlockEntityEntry<ReinforcedEncasedShaftEntity> REINFORCED_ENCASED_SHAFT_ENTITY = REGISTRATE.blockEntity("reinforced_encased_shaft",ReinforcedEncasedShaftEntity::new)
            .visual(() -> SingleAxisRotatingVisual::shaft, false)
            .validBlocks(REINFORCED_ANDESITE_ENCASED_SHAFT,REINFORCED_BRASS_ENCASED_SHAFT)
            .renderer(() -> ShaftRenderer::new)
            .register();
    public static final BlockEntry<ReinforcedEncasedCogwheelBlock> REINFORCED_ANDESITE_COGWHEEL = registerReinforcedEncasedCogwheelBlock("reinforced_andesite_encased_cogwheel",REINFORCED_ANDESITE_CASING,AllBlocks.ANDESITE_ENCASED_COGWHEEL, false, AllSpriteShifts.ANDESITE_CASING,AllSpriteShifts.ANDESITE_ENCASED_COGWHEEL_SIDE, AllSpriteShifts.ANDESITE_ENCASED_COGWHEEL_OTHERSIDE);
    public static final BlockEntry<ReinforcedEncasedCogwheelBlock> REINFORCED_ANDESITE_LARGE_COGWHEEL = registerReinforcedEncasedCogwheelBlock("reinforced_andesite_encased_large_cogwheel",REINFORCED_ANDESITE_CASING,AllBlocks.ANDESITE_ENCASED_LARGE_COGWHEEL, true, AllSpriteShifts.ANDESITE_CASING,null,null);
    public static final BlockEntry<ReinforcedEncasedCogwheelBlock> REINFORCED_BRASS_COGWHEEL = registerReinforcedEncasedCogwheelBlock("reinforced_brass_encased_cogwheel",REINFORCED_BRASS_CASING,AllBlocks.BRASS_ENCASED_COGWHEEL, false, AllSpriteShifts.BRASS_CASING,AllSpriteShifts.BRASS_ENCASED_COGWHEEL_SIDE, AllSpriteShifts.BRASS_ENCASED_COGWHEEL_OTHERSIDE);
    public static final BlockEntry<ReinforcedEncasedCogwheelBlock> REINFORCED_BRASS_LARGE_COGWHEEL = registerReinforcedEncasedCogwheelBlock("reinforced_brass_encased_large_cogwheel",REINFORCED_BRASS_CASING,AllBlocks.BRASS_ENCASED_LARGE_COGWHEEL, true, AllSpriteShifts.BRASS_CASING,null,null);
    public static final BlockEntityEntry<ReinforcedEncasedCogwheelBlockEntity> REINFORCED_ENCASED_COGWHEEL_ENTITY = REGISTRATE.blockEntity("reinforced_encased_cogwheel",ReinforcedEncasedCogwheelBlockEntity::new)
            .visual(() -> EncasedCogVisual::small, false)
            .validBlocks(REINFORCED_ANDESITE_COGWHEEL,REINFORCED_BRASS_COGWHEEL)
            .renderer(() -> EncasedCogRenderer::small)
            .register();
    public static final BlockEntityEntry<ReinforcedEncasedCogwheelBlockEntity> REINFORCED_ENCASED_LARGE_COGWHEEL_ENTITY = REGISTRATE.blockEntity("reinforced_encased_large_cogwheel",ReinforcedEncasedCogwheelBlockEntity::new)
            .visual(() -> EncasedCogVisual::large, false)
            .validBlocks(REINFORCED_ANDESITE_LARGE_COGWHEEL,REINFORCED_BRASS_LARGE_COGWHEEL)
            .renderer(() -> EncasedCogRenderer::large)
            .register();
    public static final BlockEntry<ReinforcedGantryCarriageBlock> REINFORCED_GANTRY_CARRIAGE = REGISTRATE
            .block("reinforced_gantry_carriage",ReinforcedGantryCarriageBlock::new)
            .properties(p->SCBEBlocks.reinforcedCopy(AllBlocks.GANTRY_CARRIAGE.get(),UnaryOperator.identity()).noOcclusion())
            .setData(ProviderType.BLOCKSTATE,NonNullBiConsumer.noop())
            .setData(ProviderType.LOOT,NonNullBiConsumer.noop())
            .setData(ProviderType.LANG,NonNullBiConsumer.noop())
            .item().setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop()) // No item model data
            .build()
            .register();
    public static final BlockEntityEntry<ReinforcedGantryCarriageBlockEntity> REINFORCED_GANTRY_CARRIAGE_ENTITY = REGISTRATE.blockEntity("reinforced_gantry_pinion",ReinforcedGantryCarriageBlockEntity::new)
            .visual(() -> GantryCarriageVisual::new)
            .validBlock(REINFORCED_GANTRY_CARRIAGE)
            .renderer(() -> GantryCarriageRenderer::new)
            .register();

    public static final Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> REINFORCED_COPPER_SHINGLES = registerCopperShingles(AllBlocks.COPPER_SHINGLES,false, AllSpriteShifts.COPPER_SHINGLES::get,"copper_roof_top");
    public static final Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> REINFORCED_WAXED_COPPER_SHINGLES = registerCopperShingles(AllBlocks.COPPER_SHINGLES,true,AllSpriteShifts.COPPER_SHINGLES::get,"copper_roof_top");
    public static final Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> REINFORCED_COPPER_TILES = registerCopperShingles(AllBlocks.COPPER_TILES,false, AllSpriteShifts.COPPER_TILES::get,"copper_roof_top");
    public static final Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> REINFORCED_WAXED_COPPER_TILES = registerCopperShingles(AllBlocks.COPPER_TILES,true, AllSpriteShifts.COPPER_TILES::get,"copper_roof_top");

    private static Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> registerCopperShingles(CopperBlockSet copperBlockSet,boolean waxed, Function<WeatheringCopper.WeatherState,CTSpriteShiftEntry> connectTexture,String endTextureS){
        Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> reinforcedBlocks = new HashMap<>();
        for (WeatheringCopper.WeatherState state : WeatheringCopper.WeatherState.values()) {
            Map<CopperBlockSet.Variant<? extends Block>,BlockEntry<? extends Block>> reinforcedWBlocks = new HashMap<>();
            ResourceLocation endTexture = Create.asResource("block/copper/"+getWeatherStatePrefix(state)+endTextureS);
            Consumer<BlockBuilder<? extends Block,CreateRegistrate>> addConnectTexture = builder->{
                builder.onRegister(block->CreateRegistrate.connectedTextures(()->new RoofBlockCTBehaviour(connectTexture.apply(state))).accept(block));
            };


            CopperBlockSet.BlockVariant blockVariant = CopperBlockSet.BlockVariant.INSTANCE;
            BlockEntry<?> blockEntry = copperBlockSet.get(blockVariant,state,waxed);
            ResourceLocation originalId = blockEntry.getId();
            String reinforcedBlockId = "reinforced_" + originalId.getPath();
            ResourceLocation sideTexture = Create.asResource("block/copper/"+originalId.getPath().replace("waxed_",""));
            BlockEntry<BaseReinforcedBlock> reinforcedBlock = registerCopperShinglesBlock(
                    blockVariant,copperBlockSet,state,waxed,
                    (id,vanillaBlock)->registerReinforcedBlock(id, vanillaBlock::get,addConnectTexture::accept),
                    reg->new SCBEBlockModelData(reinforcedBlockId,reg,"block/reinforced_cube_column", Map.of(
                    "end",endTexture,
                    "side",sideTexture
                    )),SCBEBlockLootData::dropSelf
            );
            reinforcedWBlocks.put(blockVariant, reinforcedBlock);


            CopperBlockSet.StairVariant stairVariant = CopperBlockSet.StairVariant.INSTANCE;
            BlockEntry<ReinforcedStairsBlock> reinforcedStairBlock = registerCopperShinglesBlock(
                    stairVariant,copperBlockSet,state,waxed,
                    (id,vanillaBlock)->registerReinforcedStairBlock(id, vanillaBlock::get,addConnectTexture::accept),
                    reg->new SCBEBlockModelData(reg.getId().getPath(),reg,"这个参数不使用",Map.of(
                            "bottom",endTexture,"top",endTexture,"side",sideTexture
                    ),STAIRS),SCBEBlockLootData::dropSelf
            );
            reinforcedWBlocks.put(stairVariant, reinforcedStairBlock);


            CopperBlockSet.SlabVariant slabVariant = CopperBlockSet.SlabVariant.INSTANCE;
            BlockEntry<ReinforcedSlabBlock> reinforcedSlabBlock = registerCopperShinglesBlock(
                    slabVariant,copperBlockSet,state,waxed,
                    (id,vanillaBlock)->registerReinforcedSlabBlock(id, vanillaBlock::get,addConnectTexture::accept),
                    reg->new SCBEBlockModelData(reg.getId().getPath(),reg,"这个参数不使用", Map.of(
                            "bottom",endTexture,"top",endTexture,"side",sideTexture
                    ),SLAB),reg->new SCBEBlockLootData(reg, SCBEBlockLootData.BlockLootType.SLAB)
            );
            reinforcedWBlocks.put(slabVariant, reinforcedSlabBlock);


            reinforcedBlocks.put(state, reinforcedWBlocks);
        }
        return reinforcedBlocks;
    }

    private static <T extends Block> BlockEntry<T> registerCopperShinglesBlock(
            CopperBlockSet.Variant<?> variant,
            CopperBlockSet copperBlockSet, WeatheringCopper.WeatherState state, boolean waxed,
            BiFunction<String,BlockEntry<?>, BlockEntry<T>> createEntry,
            Function<BlockEntry<T>,SCBEBlockModelData> modelData,
            Function<BlockEntry<T>,SCBEBlockLootData> lootData
    ){
        BlockEntry<?> blockEntry = copperBlockSet.get(variant,state,waxed);
        ResourceLocation originalBlockId = blockEntry.getId();
        String reinforcedBlockId = "reinforced_" + originalBlockId.getPath();
        BlockEntry<T> reg = createEntry.apply(reinforcedBlockId,blockEntry);
        blockModelData.add(modelData.apply(reg));
        blockLootData.add(lootData.apply(reg));
        blockTagData.add(SCBEBlockTagData.mineWithPickaxe(reg::get));
        return reg;
    }

    private static void addCopperToCreativeTab(Map<WeatheringCopper.WeatherState, Map<CopperBlockSet.Variant<? extends Block>, BlockEntry<? extends Block>>> cMap){
        cMap.forEach((w,eMap)->{
            eMap.forEach((v,reg)->{
                creativeTabItems.add(reg::get);
            });
        });
    }

    private static BlockEntry<ReinforcedCasingBlock> registerReinforcedCasingBlock(String name, BlockEntry<CasingBlock> originalBlock,CTSpriteShiftEntry ctSpriteShiftEntry, String texture){
        BlockEntry<ReinforcedCasingBlock> r = registerReinforcedBlock(name,p->new ReinforcedCasingBlock(p, originalBlock.get()),
                builder->builder
                        .properties(p->SCBEBlocks.reinforcedCopy(originalBlock.get(),UnaryOperator.identity()))
                        .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ctSpriteShiftEntry)))
                        .onRegister(casingConnectivity((b,cc)->cc.makeCasing(b,ctSpriteShiftEntry)))
        );
        SCBEBlocks.registerReinforcedBlockMapping(r,r);
        blockModelData.add(new SCBEBlockModelData(name,r,"block/reinforced_cube_all",Map.of("all",Create.asResource(texture))));
        blockLootData.add(SCBEBlockLootData.dropSelf(r));
        blockTagData.add(new SCBEBlockTagData.Builder(r).add(BlockTags.MINEABLE_WITH_AXE).add(BlockTags.MINEABLE_WITH_PICKAXE).add(AllTags.AllBlockTags.CASING.tag).reinforced().build());
        return r;
    }
    private static BlockEntry<ReinforcedEncasedShaft> registerReinforcedEncasedShaftBlock(String name,BlockEntry<ReinforcedCasingBlock> casingBlock, BlockEntry<EncasedShaftBlock> originalBlock, CTSpriteShiftEntry ctSpriteShiftEntry, String casingTexture, String openingTexture) {
        BlockEntry<ReinforcedEncasedShaft> r = registerReinforcedBlock(name, p->new ReinforcedEncasedShaft(p,casingBlock::get, originalBlock.get()),
                builder->builder
                        .properties(p->SCBEBlocks.reinforcedCopy(originalBlock.get(),UnaryOperator.identity()))
                        .transform(EncasingRegistry.addVariantTo(AllBlocks.SHAFT))
                        .onRegister(connectedTextures(() -> new EncasedCTBehaviour(ctSpriteShiftEntry)))
                        .onRegister(casingConnectivity((b,cc)->cc.make(
                                b,ctSpriteShiftEntry, (blockState,f)-> f.getAxis() != blockState.getValue(EncasedShaftBlock.AXIS)
                        ))),true,false
        );
        SCBEBlocks.registerReinforcedBlockMapping(r,r);
        Map<String,ResourceLocation> textures = Map.of("casing",Create.asResource(casingTexture),"opening",Create.asResource(openingTexture));
        blockModelData.add(new SCBEBlockModelData(name,r,SecurityCraftBlockExtend.asResource("block/reinforced_encased_shaft/block"),textures,null, ENCASED_SHAFT,
                new SCBEBlockModelData(name,r,SecurityCraftBlockExtend.asResource("block/reinforced_encased_shaft/item"),textures, SIMPLE)));
        blockLootData.add(new SCBEBlockLootData(r, SCBEBlockLootData.BlockLootType.SPECIAL,Set.of(AllBlocks.SHAFT)));
        blockTagData.add(new SCBEBlockTagData.Builder(r).add(BlockTags.MINEABLE_WITH_AXE).add(BlockTags.MINEABLE_WITH_PICKAXE).add(AllTags.AllBlockTags.CASING.tag).reinforced().build());
        return r;
    }

    private static BlockEntry<ReinforcedEncasedCogwheelBlock> registerReinforcedEncasedCogwheelBlock(String name, BlockEntry<ReinforcedCasingBlock> casingBlock, BlockEntry<EncasedCogwheelBlock> originalBlock,boolean isLarge , CTSpriteShiftEntry casingShift, CTSpriteShiftEntry sideShift, CTSpriteShiftEntry otherSideShift) {
        BlockEntry<ReinforcedEncasedCogwheelBlock> r = registerReinforcedBlock(name, p->new ReinforcedEncasedCogwheelBlock(p,casingBlock::get, originalBlock.get(),isLarge),builder-> {
                    builder
                            .properties(p -> SCBEBlocks.reinforcedCopy(originalBlock.get(), UnaryOperator.identity()))
                            .transform(EncasingRegistry.addVariantTo(isLarge ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL))
                            .onRegister(CreateRegistrate.casingConnectivity((block, cc) -> cc.make(block, casingShift,
                                    (s, f) -> f.getAxis() == s.getValue(EncasedCogwheelBlock.AXIS)
                                            && !s.getValue(f.getAxisDirection() == Direction.AxisDirection.POSITIVE ? EncasedCogwheelBlock.TOP_SHAFT
                                            : EncasedCogwheelBlock.BOTTOM_SHAFT))));
                    if (isLarge){
                        builder.onRegister(connectedTextures(() -> new EncasedCogCTBehaviour(casingShift)));
                    }else {
                        builder.onRegister(connectedTextures(() -> new EncasedCogCTBehaviour(casingShift, Couple.create(sideShift, otherSideShift))));
                    }
                }
        );
        SCBEBlocks.registerReinforcedBlockMapping(r,r);
        blockLootData.add(new SCBEBlockLootData(r, SCBEBlockLootData.BlockLootType.SPECIAL,Set.of(isLarge ? AllBlocks.LARGE_COGWHEEL : AllBlocks.COGWHEEL)));
        blockTagData.add(new SCBEBlockTagData.Builder(r).add(BlockTags.MINEABLE_WITH_AXE).add(BlockTags.MINEABLE_WITH_PICKAXE).add(AllTags.AllBlockTags.CASING.tag).reinforced().build());
        return r;
    }

    public static void registerPaletteStoneBlocks(AllPaletteStoneTypes stoneTypes) {
        registerPaletteStoneBlocks(stoneTypes,false,false);
    }
    public static void registerPaletteStoneBlocks(AllPaletteStoneTypes stoneTypes,boolean registerBaseBlock,boolean hasNaturalVariants) {
        PaletteBlockPattern[] patterns = stoneTypes.variantTypes;
        PalettesVariantEntry variants = stoneTypes.getVariants();
        String stoneTypesName = stoneTypes.name().toLowerCase();

        if (registerBaseBlock){
            Map<String,ResourceLocation> modelTextures = new HashMap<>();
            if (hasNaturalVariants){
                for (int textureIndex = 0; textureIndex < 4; textureIndex++) {
                    modelTextures.put(
                            stoneTypesName + "_" + textureIndex,
                            paletteTexture("natural/" + stoneTypesName + "_" + textureIndex)
                    );
                }
            }else {
                modelTextures.put(
                        "reinforced_" +  stoneTypesName,
                        paletteTexture(stoneTypesName)
                );
            }
            registerReinforcedStoneBlock("reinforced_" + stoneTypesName, stoneTypes.getBaseBlock(), modelTextures);
        }

        int partialIdx = 0;

        for (int i = 0; i < patterns.length; i++) {
            PaletteBlockPattern pattern = patterns[i];

            // ================= 整块方块 =================
            BlockEntry<? extends Block> blockEntry = variants.registeredBlocks.get(i);
            String name = blockEntry.getId().getPath();
            String reinforcedName = "reinforced_" + name;
            BlockEntry<? extends BaseReinforcedBlock> reinforced;
            if (pattern.equals(LAYERED)){
                final String variant = stoneTypesName;
                reinforced = registerReinforcedBlock(reinforcedName, blockEntry::get,
                    builder -> builder.onRegister(
                            CreateRegistrate.connectedTextures(() ->
                                    new HorizontalCTBehaviour(
                                            createCTShift(variant, "layered", AllCTTypes.HORIZONTAL_KRYPPERS),
                                            createCTShift(variant, "cap",     AllCTTypes.OMNIDIRECTIONAL)
                                    )
                            )
                    )
                );
            }else if (pattern.equals(PaletteBlockPattern.PILLAR)) {
                final String variant = stoneTypesName;
                reinforced = registerReinforcedPillarBlock(reinforcedName, blockEntry::get,
                        b->b.onRegister(
                                CreateRegistrate.connectedTextures(() ->
                                        new RotatedPillarCTBehaviour(
                                                createCTShift(variant, "pillar", AllCTTypes.RECTANGLE),
                                                createCTShift(variant, "cap",    AllCTTypes.OMNIDIRECTIONAL)
                                        )
                                )
                        )
                );
            } else {
                reinforced = registerReinforcedBlock(reinforcedName, blockEntry::get);
            }

            SecurityCraftBlockExtend.LOGGER.info(
                    "Registered reinforced block: {} (pattern={})", reinforcedName, pattern);

            String blockModel;
            Map<String, ResourceLocation> blockTextures;
            SCBEBlockModelData.BlockType blockType = SIMPLE;
            if (pattern.equals(LAYERED)) {
                blockModel = "block/reinforced_cube_column";
                blockTextures = Map.of(
                        "end", paletteTexture(stoneTypesName, "cap"),
                        "side", paletteTexture(stoneTypesName, "layered")
                );
            } else if (pattern.equals(PaletteBlockPattern.PILLAR)) {
                blockModel = "block/reinforced_cube_column";
                blockTextures = Map.of(
                        "end", paletteTexture(stoneTypesName, "cap"),
                        "side", paletteTexture(stoneTypesName, "pillar")
                );
                blockType = SCBEBlockModelData.BlockType.PILLAR;
            } else {// CUT / BRICKS / SMALL_BRICKS / POLISHED —— 都是 cube_all
                blockModel = "block/reinforced_cube_all";
                blockTextures = Map.of(
                        "all", paletteTexture(stoneTypesName, pattern.getTexture(0))
                );
            }
            blockModelData.add(new SCBEBlockModelData(
                    reinforcedName, reinforced, blockModel, blockTextures,blockType
            ));

            blockLootData.add(new SCBEBlockLootData(reinforced, SCBEBlockLootData.BlockLootType.DROP_SELF));
            blockTagData.add(SCBEBlockTagData.mineWithPickaxe(reinforced::get));

            // ================= 该 pattern 下的 partials =================
            for (PaletteBlockPartial<?> partial : pattern.getPartials()) {
                BlockEntry<? extends Block> partialEntry = variants.registeredPartials.get(partialIdx++);
                String partialPath = partialEntry.getId().getPath();
                String reinforcedPartialName = "reinforced_" + partialPath;

                if (partial == PaletteBlockPartial.STAIR) {
                    BlockEntry<ReinforcedStairsBlock> reinforcedStair =
                            registerReinforcedStairBlock(reinforcedPartialName, partialEntry::get);

                    SecurityCraftBlockExtend.LOGGER.info(
                            "Registered reinforced stair: {} (pattern={})", reinforcedPartialName, pattern);

                    ResourceLocation texture = paletteTexture(stoneTypesName, pattern.getTexture(0));
                    blockModelData.add(new SCBEBlockModelData(
                            reinforcedPartialName,
                            reinforcedStair,
                            "block/reinforced_stairs",
                            Map.of("bottom", texture, "top", texture, "side", texture),
                            STAIRS
                    ));

                    blockLootData.add(new SCBEBlockLootData(reinforcedStair, SCBEBlockLootData.BlockLootType.DROP_SELF));
                    blockTagData.add(new SCBEBlockTagData.Builder(reinforcedStair).pickaxe().reinforced().add(BlockTags.STAIRS).build());
                } else if (partial == PaletteBlockPartial.SLAB || partial == PaletteBlockPartial.UNIQUE_SLAB) {
                    BlockEntry<ReinforcedSlabBlock> reinforcedSlab =
                            registerReinforcedSlabBlock(reinforcedPartialName, partialEntry::get);

                    SecurityCraftBlockExtend.LOGGER.info(
                            "Registered reinforced slab: {} (pattern={})", reinforcedPartialName, pattern);

                    ResourceLocation texture = paletteTexture(stoneTypesName, pattern.getTexture(0));
                    blockModelData.add(new SCBEBlockModelData(
                            reinforcedPartialName,
                            reinforcedSlab,
                            "block/reinforced_slab",
                            Map.of("bottom", texture, "top", texture, "side", texture),
                            SLAB
                    ));

                    blockLootData.add(new SCBEBlockLootData(reinforcedSlab, SCBEBlockLootData.BlockLootType.SLAB));
                    blockTagData.add(new SCBEBlockTagData.Builder(reinforcedSlab).pickaxe().reinforced().add(BlockTags.SLABS).build());
                } else if (partial == PaletteBlockPartial.WALL) {
                    BlockEntry<ReinforcedWallBlock> reinforcedWall =
                            registerReinforcedWallBlock(reinforcedPartialName, partialEntry::get);

                    SecurityCraftBlockExtend.LOGGER.info(
                            "Registered reinforced wall: {} (pattern={})", reinforcedPartialName, pattern);

                    ResourceLocation texture = paletteTexture(stoneTypesName, pattern.getTexture(0));
                    blockModelData.add(new SCBEBlockModelData(
                            reinforcedPartialName,
                            reinforcedWall,
                            "block/reinforced_wall_inventory",
                            Map.of("wall", texture),
                            WALL
                    ));

                    blockLootData.add(new SCBEBlockLootData(reinforcedWall, SCBEBlockLootData.BlockLootType.DROP_SELF));
                    blockTagData.add(new SCBEBlockTagData.Builder(reinforcedWall).pickaxe().reinforced().add(BlockTags.WALLS).build());
                } else {
                    SecurityCraftBlockExtend.LOGGER.warn(
                            "Unhandled partial type: {} (pattern={}, class={})",
                            reinforcedPartialName, pattern, partial.getClass().getSimpleName());
                }
            }
        }
    }

    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, ResourceLocation sideTexture, Supplier<Block> vanillaBlock, Set<ResourceLocation> endTextures, String renderType, Supplier<ConnectedTextureBehaviour> connectedTexture){
        BlockEntry<ReinforcedGlassBlock> reg = registerReinforcedGlassBlock(id, vanillaBlock, b-> b.onRegister(CreateRegistrate.connectedTextures(
                connectedTexture
        )));

        Iterator<ResourceLocation> iterator = endTextures.iterator();
        int index = 1;
        while (iterator.hasNext()){
            ResourceLocation endTexture = iterator.next();
            blockModelData.add(new SCBEBlockModelData(
                    id+"_"+index, reg, "block/reinforced_cube_column",
                    Map.of("end", endTexture, "side", sideTexture),
                    renderType,
                    SIMPLE
            ));
            index++;
        }

        blockLootData.add(SCBEBlockLootData.dropSelf(reg));
        blockTagData.add(new  SCBEBlockTagData.Builder(reg).reinforced().build());
        creativeTabItems.add(reg::get);
        return reg;
    }
    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, ResourceLocation originId, Supplier<Block> vanillaBlock, ResourceLocation endTexture, String renderType, Supplier<ConnectedTextureBehaviour> connectedTexture) {
        return registerReinforcedWindow(id,originId,vanillaBlock,Set.of(endTexture),renderType,connectedTexture);
    }
    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation endTexture, String renderType, Supplier<ConnectedTextureBehaviour> connectedTexture) {
        String sideTexturePath = "block/palettes/" + originId;
        return registerReinforcedWindow(id,Create.asResource(sideTexturePath),vanillaBlock,Set.of(endTexture),renderType,connectedTexture);
    }
    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation endTexture, Supplier<CTSpriteShiftEntry> ctShift, String renderType){
        return registerReinforcedWindow(id,originId,vanillaBlock,endTexture,renderType,()->new HorizontalCTBehaviour(ctShift.get()));
    }
    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation endTexture) {
        return registerReinforcedWindow(id, originId, vanillaBlock, endTexture, "minecraft:cutout_mipped");
    }
    protected static BlockEntry<ReinforcedGlassBlock> registerReinforcedWindow(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation endTexture, String renderType) {
        String sideTexturePath = "block/palettes/" + originId;
        return registerReinforcedWindow(id,originId,vanillaBlock,endTexture,()->CTSpriteShifter.getCT(AllCTTypes.VERTICAL, Create.asResource(sideTexturePath),Create.asResource(sideTexturePath+"_connected")),renderType);
    }
    protected static BlockEntry<ReinforcedPaneBlock> registerReinforcedWindowPane(String id, ResourceLocation originId, Supplier<Block> vanillaBlock, ResourceLocation edgeTexture, String renderType, Supplier<ConnectedTextureBehaviour> connectedTexture){

        BlockEntry<ReinforcedPaneBlock> reg = registerReinforcedPaneBlock(id, vanillaBlock,b->{
            b.onRegister(CreateRegistrate.connectedTextures(
                    connectedTexture
            ));
        }, true);

        blockModelData.add(new SCBEBlockModelData(
                id,reg,"",
                Map.of("edge",edgeTexture,"pane",originId),
                renderType,
                CREATE_CONNECTED_PANE
        ));

        blockLootData.add(SCBEBlockLootData.dropSelf(reg));
        blockTagData.add(new  SCBEBlockTagData.Builder(reg).reinforced().add(SCTags.Blocks.REINFORCED_GLASS_PANES).build());
        creativeTabItems.add(reg::get);
        return reg;
    }
    protected static BlockEntry<ReinforcedPaneBlock> registerReinforcedWindowPane(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation edgeTexture, String renderType, Supplier<ConnectedTextureBehaviour> connectedTexture) {
        String paneTexturePath = "block/palettes/" + originId;
        return registerReinforcedWindowPane(id,Create.asResource(paneTexturePath),vanillaBlock,edgeTexture,renderType,connectedTexture);
    }
    protected static BlockEntry<ReinforcedPaneBlock> registerReinforcedWindowPane(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation edgeTexture, Supplier<CTSpriteShiftEntry> ctShift, String renderType){
        return registerReinforcedWindowPane(id,originId,vanillaBlock,edgeTexture,renderType,()->new GlassPaneCTBehaviour(ctShift.get()));
    }
    protected static BlockEntry<ReinforcedPaneBlock> registerReinforcedWindowPane(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation edgeTexture, String renderType) {
        String paneTexturePath = "block/palettes/" + originId;
        return registerReinforcedWindowPane(id,originId,vanillaBlock,edgeTexture,()->CTSpriteShifter.getCT(AllCTTypes.VERTICAL, Create.asResource(paneTexturePath),Create.asResource(paneTexturePath+"_connected")),renderType);
    }
    protected static BlockEntry<ReinforcedPaneBlock> registerReinforcedWindowPane(String id, String originId, Supplier<Block> vanillaBlock, ResourceLocation edgeTexture) {
        return registerReinforcedWindowPane(id, originId, vanillaBlock, edgeTexture, "minecraft:cutout_mipped");
    }

    private static ResourceLocation paletteTexture(String variant, String texture) {
        String fileName = variant + (texture.equals("cut") ? "_" : "_cut_") + texture;
        return paletteTexture(texture + "/" + fileName);
    }

    private static ResourceLocation paletteTexture(String texture) {
        return Create.asResource("block/palettes/stone_types/" + texture);
    }

    /**
     * 按 Create 的 ct(...) 语义，构造一个指向 _connected 变体的 CT shift。
     * src 就是 paletteTexture 生成的路径。
     */
    private static CTSpriteShiftEntry createCTShift(String variant, String texture, CTType type) {
        ResourceLocation src = paletteTexture(variant, texture);
        ResourceLocation target = ResourceLocation.tryBuild(src.getNamespace(), src.getPath() + "_connected");
        return CTSpriteShifter.getCT(type, src, target);
    }

    public static void register(IEventBus modEventBus){
        // extra reinforced mapping
        SCBEBlocks.registerReinforcedBlockMapping(REINFORCED_MECHANICAL_PISTON_BLOCK,REINFORCED_MECHANICAL_PISTON_BLOCK);
        SCBEBlocks.registerReinforcedBlockMapping(REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK,REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK);
        SCBEBlocks.registerReinforcedBlockMapping(REINFORCED_GANTRY_CARRIAGE,REINFORCED_GANTRY_CARRIAGE);

        REGISTRATE.registerEventListeners(modEventBus);
    }

    public static void onCommonSetup(){
        BlockStressValues.IMPACTS.register(REINFORCED_MECHANICAL_PISTON_BLOCK.get(), () -> 4.0);
        BlockStressValues.IMPACTS.register(REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK.get(), () -> 4.0);
    }

    /**
     * 该模块所有需要数据生成的方块模型信息。
     * 注意这里只返回 Supplier，不会在类加载时立即访问方块实例。
     */
    public static List<SCBEBlockModelData> getBlockModelData() {
         blockModelData.addAll(List.of(
                new SCBEBlockModelData(
                        "reinforced_brass_block",
                        REINFORCED_BRASS_BLOCK,
                        "block/reinforced_cube_all",
                        Map.of("all", Create.asResource("block/brass_block"))
                ),
                 new SCBEBlockModelData(
                        "reinforced_andesite_alloy_block",
                        REINFORCED_ANDESITE_ALLOY_BLOCK,
                         "block/reinforced_cube_all",
                        Map.of("all", Create.asResource("block/andesite_block"))
                 ),
                 new SCBEBlockModelData(
                         "reinforced_industrial_iron_block",
                         REINFORCED_INDUSTRIAL_IRON_BLOCK,
                         "block/reinforced_cube_column",
                         Map.of("side", Create.asResource("block/industrial_iron_block"),"end", Create.asResource("block/industrial_iron_block_top"))
                 ),
                 new SCBEBlockModelData(
                         "reinforced_weathered_iron_block",
                         REINFORCED_WEATHERED_IRON_BLOCK,
                         "block/reinforced_cube_column",
                         Map.of("side", Create.asResource("block/weathered_iron_block"),"end", Create.asResource("block/weathered_iron_block_top"))
                 ),
                 new SCBEBlockModelData(
                         "reinforced_framed_glass",
                         REINFORCED_FRAMED_GLASS,
                         "block/reinforced_cube_all",
                         Map.of("all", Create.asResource("block/palettes/framed_glass")),
                         "minecraft:cutout",
                         SIMPLE
                 ),
                 new SCBEBlockModelData(
                         "reinforced_horizontal_framed_glass",
                         REINFORCED_HORIZONTAL_FRAMED_GLASS,
                         "block/reinforced_cube_all",
                         Map.of("all", Create.asResource("block/palettes/framed_glass")),
                         "minecraft:cutout",
                         SIMPLE,
                         new SCBEBlockModelData(
                                 "reinforced_horizontal_framed_glass",
                                 REINFORCED_HORIZONTAL_FRAMED_GLASS,
                                 "block/reinforced_cube_column",
                                 Map.of("end", Create.asResource("block/palettes/framed_glass"), "side", Create.asResource("block/palettes/horizontal_framed_glass")),
                                 "minecraft:cutout",
                                 SIMPLE
                         )
                 ),
                 new SCBEBlockModelData(
                         "reinforced_vertical_framed_glass",
                         REINFORCED_VERTICAL_FRAMED_GLASS,
                         "block/reinforced_cube_all",
                         Map.of("all", Create.asResource("block/palettes/framed_glass")),
                         "minecraft:cutout",
                         SIMPLE,
                         new SCBEBlockModelData(
                                 "reinforced_vertical_framed_glass",
                                 REINFORCED_VERTICAL_FRAMED_GLASS,
                                 "block/reinforced_cube_column",
                                 Map.of("end", Create.asResource("block/palettes/framed_glass"), "side", Create.asResource("block/palettes/vertical_framed_glass")),
                                 "minecraft:cutout",
                                 SIMPLE
                         )
                 ),
                 new SCBEBlockModelData(
                         "reinforced_tiled_glass",
                         REINFORCED_TILED_GLASS,
                         "block/reinforced_cube_all",
                         Map.of("all", Create.asResource("block/palettes/tiled_glass")),
                         "minecraft:cutout",
                         SIMPLE
                 ),
                 new SCBEBlockModelData(
                         "reinforced_framed_glass_pane",
                         REINFORCED_FRAMED_GLASS_PANE,
                         "不使用，任意占位",
                         Map.of("edge", SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass_pane_top"),"pane", SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass")),
                         "minecraft:cutout",
                         CREATE_CONNECTED_PANE
                 ),
                 new SCBEBlockModelData(
                         "reinforced_horizontal_framed_glass_pane",
                         REINFORCED_HORIZONTAL_FRAMED_GLASS_PANE,
                         "不使用，任意占位",
                         Map.of("edge", SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass_pane_top"),"pane", SecurityCraftBlockExtend.asResource("block/reinforced_horizontal_framed_glass")),
                         "minecraft:cutout",
                         CREATE_CONNECTED_PANE
                 ),
                 new SCBEBlockModelData(
                         "reinforced_vertical_framed_glass_pane",
                         REINFORCED_VERTICAL_FRAMED_GLASS_PANE,
                         "不使用，任意占位",
                         Map.of("edge", SecurityCraftBlockExtend.asResource("block/reinforced_framed_glass_pane_top"),"pane", SecurityCraftBlockExtend.asResource("block/reinforced_vertical_framed_glass")),
                         "minecraft:cutout",
                         CREATE_CONNECTED_PANE
                 ),
                 createBars(
                         "reinforced_brass_bars", REINFORCED_BRASS_BARS,
                          SecurityCraftBlockExtend.asResource("block/reinforced_brass_bars"),
                          Create.asResource("block/bars/brass_bars_edge"),
                          SecurityCraftBlockExtend.asResource("block/reinforced_brass_bars")
                 ),
                createBars(
                        "reinforced_andesite_bars",REINFORCED_ANDESITE_BARS,
                        SecurityCraftBlockExtend.asResource("block/reinforced_andesite_bars"),
                        Create.asResource("block/bars/andesite_bars_edge"),
                        SecurityCraftBlockExtend.asResource("block/reinforced_andesite_bars")
                ),
                 createBars(
                         "reinforced_copper_bars",REINFORCED_COPPER_BARS,
                         SecurityCraftBlockExtend.asResource("block/reinforced_copper_bars"),
                         Create.asResource("block/bars/copper_bars_edge"),
                         SecurityCraftBlockExtend.asResource("block/reinforced_copper_bars")
                 ),
                new SCBEBlockModelData(
                        "reinforced_track",
                        REINFORCED_TRACK,
                        "不使用，任意占位",
                        Map.of("item",Create.asResource("item/track")),
                        "minecraft:cutout_mipped",
                        CREATE_TRACK
                )
         ));
        return blockModelData;
    }

    public static List<SCBEBlockLootData> getBlockLootData() {
        blockLootData.addAll(List.of(
                SCBEBlockLootData.dropSelf(REINFORCED_BRASS_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_ANDESITE_ALLOY_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_INDUSTRIAL_IRON_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_WEATHERED_IRON_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_FRAMED_GLASS),
                SCBEBlockLootData.dropSelf(REINFORCED_HORIZONTAL_FRAMED_GLASS),
                SCBEBlockLootData.dropSelf(REINFORCED_VERTICAL_FRAMED_GLASS),
                SCBEBlockLootData.dropSelf(REINFORCED_TILED_GLASS),
                SCBEBlockLootData.dropSelf(REINFORCED_FRAMED_GLASS_PANE),
                SCBEBlockLootData.dropSelf(REINFORCED_HORIZONTAL_FRAMED_GLASS_PANE),
                SCBEBlockLootData.dropSelf(REINFORCED_VERTICAL_FRAMED_GLASS_PANE),
                SCBEBlockLootData.dropSelf(REINFORCED_BRASS_BARS),
                SCBEBlockLootData.dropSelf(REINFORCED_ANDESITE_BARS),
                SCBEBlockLootData.dropSelf(REINFORCED_COPPER_BARS),
                SCBEBlockLootData.dropSelf(REINFORCED_MECHANICAL_PISTON_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK),
                SCBEBlockLootData.dropSelf(REINFORCED_TRACK)
                )
        );
        return blockLootData;
    }

    public static List<SCBEBlockTagData> getBlockTagData() {
        blockTagData.addAll(List.of(
                new SCBEBlockTagData.Builder(REINFORCED_BRASS_BLOCK).pickaxe().ironTool().reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_ANDESITE_ALLOY_BLOCK).pickaxe().add(BlockTags.NEEDS_STONE_TOOL).reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_INDUSTRIAL_IRON_BLOCK).pickaxe().add(BlockTags.NEEDS_STONE_TOOL).reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_WEATHERED_IRON_BLOCK).pickaxe().add(BlockTags.NEEDS_STONE_TOOL).reinforced().build(),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_FRAMED_GLASS::get),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_HORIZONTAL_FRAMED_GLASS::get),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_VERTICAL_FRAMED_GLASS::get),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_TILED_GLASS::get),
                new SCBEBlockTagData.Builder(REINFORCED_FRAMED_GLASS_PANE).pickaxe().reinforced().add(SCTags.Blocks.REINFORCED_GLASS_PANES).build(),
                new SCBEBlockTagData.Builder(REINFORCED_HORIZONTAL_FRAMED_GLASS_PANE).pickaxe().reinforced().add(SCTags.Blocks.REINFORCED_GLASS_PANES).build(),
                new SCBEBlockTagData.Builder(REINFORCED_VERTICAL_FRAMED_GLASS_PANE).pickaxe().reinforced().add(SCTags.Blocks.REINFORCED_GLASS_PANES).build(),
                new SCBEBlockTagData.Builder(REINFORCED_BRASS_BARS).pickaxe().ironTool().add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag).reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_ANDESITE_BARS).pickaxe().add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag).reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_COPPER_BARS).pickaxe().add(AllTags.AllBlockTags.FAN_TRANSPARENT.tag).reinforced().build(),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_MECHANICAL_PISTON_BLOCK::get),
                SCBEBlockTagData.mineWithPickaxe(REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK::get),
                new SCBEBlockTagData.Builder(REINFORCED_GANTRY_CARRIAGE::get).pickaxe().add(BlockTags.MINEABLE_WITH_AXE).reinforced().build(),
                new SCBEBlockTagData.Builder(REINFORCED_TRACK).pickaxe().reinforced().add(AllTags.AllBlockTags.TRACKS.tag).build()
        ));
        return blockTagData;
    }


    public static BlockEntry<BaseReinforcedBlock> registerReinforcedBlock(String name, Supplier<Block> vanillaBlock) {
        return registerReinforcedBlock(name, vanillaBlock, (builder) -> {});
    }
    public static BlockEntry<BaseReinforcedBlock> registerReinforcedStoneBlock(String name, Supplier<Block> stone,Map<String,ResourceLocation> textures) {
        BlockEntry<BaseReinforcedBlock> blockEntry = registerReinforcedBlock(name, stone);
        for (Map.Entry<String, ResourceLocation> textureN : textures.entrySet()) {
            blockModelData.add(new SCBEBlockModelData(
                    textureN.getKey(),
                    blockEntry,
                    "block/reinforced_cube_all",
                    Map.of("all", textureN.getValue())
            ));
        }
        blockLootData.add(SCBEBlockLootData.dropSelf(blockEntry));
        blockTagData.add(SCBEBlockTagData.mineWithPickaxe(blockEntry::get));
        return blockEntry;
    }
    public static BlockEntry<BaseReinforcedBlock> registerReinforcedBlock(String name, Supplier<Block> vanillaBlock, Consumer<BlockBuilder<BaseReinforcedBlock, CreateRegistrate>> blockBuilderConsumer) {
        BlockEntry<BaseReinforcedBlock> blockEntry =  registerReinforcedBlock(name, (p) -> new BaseReinforcedBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()),blockBuilderConsumer);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }
    public static BlockEntry<ReinforcedStairsBlock> registerReinforcedStairBlock(String name, Supplier<Block> vanillaBlock) {
        return registerReinforcedStairBlock(name,vanillaBlock,b->{});
    }
    public static BlockEntry<ReinforcedStairsBlock> registerReinforcedStairBlock(String name, Supplier<Block> vanillaBlock,Consumer<BlockBuilder<ReinforcedStairsBlock, CreateRegistrate>> blockBuilderConsumer) {
        BlockEntry<ReinforcedStairsBlock> blockEntry =  registerReinforcedBlock(name, (p) -> new ReinforcedStairsBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()),blockBuilderConsumer);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }
    public static BlockEntry<ReinforcedSlabBlock> registerReinforcedSlabBlock(String name, Supplier<Block> vanillaBlock) {
        return registerReinforcedSlabBlock(name,vanillaBlock,b->{});
    }
    public static BlockEntry<ReinforcedSlabBlock> registerReinforcedSlabBlock(String name, Supplier<Block> vanillaBlock,Consumer<BlockBuilder<ReinforcedSlabBlock, CreateRegistrate>> blockBuilderConsumer) {
        BlockEntry<ReinforcedSlabBlock> blockEntry =  registerReinforcedBlock(name, (p) -> new ReinforcedSlabBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()),blockBuilderConsumer);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }
    public static BlockEntry<ReinforcedWallBlock> registerReinforcedWallBlock(String name, Supplier<Block> vanillaBlock) {
        BlockEntry<ReinforcedWallBlock> blockEntry =  registerReinforcedBlock(name, (p) -> new ReinforcedWallBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()));
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }
    public static BlockEntry<ReinforcedConnectedPillarBlock> registerReinforcedPillarBlock(
            String name, Supplier<Block> vanillaBlock,Consumer<BlockBuilder<ReinforcedConnectedPillarBlock, CreateRegistrate>> blockBuilderConsumer) {
        BlockEntry<ReinforcedConnectedPillarBlock> blockEntry = registerReinforcedBlock(name, (p) ->
                new ReinforcedConnectedPillarBlock(
                        SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()),
                        vanillaBlock.get()),
                blockBuilderConsumer);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }

    public static BlockEntry<ReinforcedGlassBlock> registerReinforcedGlassBlock(String name, Supplier<Block> vanillaBlock, Consumer<BlockBuilder<ReinforcedGlassBlock, CreateRegistrate>> blockBuilderConsumer){
        BlockEntry<ReinforcedGlassBlock> blockEntry = registerReinforcedBlock(name, (p) -> new ReinforcedGlassBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()), blockBuilderConsumer);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }

    public static BlockEntry<ReinforcedPaneBlock> registerReinforcedPaneBlock(String name, Supplier<Block> vanillaBlock, Consumer<BlockBuilder<ReinforcedPaneBlock, CreateRegistrate>> blockBuilderConsumer,boolean registerReinforcedTint){
        BlockEntry<ReinforcedPaneBlock> blockEntry = registerReinforcedBlock(name, (p) -> new ReinforcedPaneBlock(SCBEBlocks.reinforcedCopy(vanillaBlock.get(), UnaryOperator.identity()), vanillaBlock.get()), blockBuilderConsumer, registerReinforcedTint);
        SCBEBlocks.registerReinforcedBlockMapping(blockEntry,blockEntry);
        return blockEntry;
    }
    public static BlockEntry<ReinforcedPaneBlock> registerReinforcedPaneBlock(String name, Supplier<Block> vanillaBlock,boolean registerReinforcedTint) {
        return registerReinforcedPaneBlock(name, vanillaBlock, (p) -> {}, registerReinforcedTint);
    }

    public static <B extends Block> BlockEntry<B> registerReinforcedBlock(String name, Function<BlockBehaviour.Properties,B> reinforcedBlock) {
        return registerReinforcedBlock(name, reinforcedBlock, (builder) -> {});
    }
    public static <B extends Block> BlockEntry<B> registerReinforcedBlock(String name, Function<BlockBehaviour.Properties,B> reinforcedBlock, Consumer<BlockBuilder<B, CreateRegistrate>> blockBuilderConsumer) {
        return registerReinforcedBlock(name, reinforcedBlock, blockBuilderConsumer, true);
    }
    public static <B extends Block> BlockEntry<B> registerReinforcedBlock(String name, Function<BlockBehaviour.Properties,B> reinforcedBlock, Consumer<BlockBuilder<B, CreateRegistrate>> blockBuilderConsumer,boolean registerReinforcedTint,boolean addToCreateTab) {
        BlockBuilder<B, CreateRegistrate> builder = REGISTRATE
                .block(name,
                        reinforcedBlock::apply)
                .setData(ProviderType.BLOCKSTATE, NonNullBiConsumer.noop()) // No blockstate data
                .setData(ProviderType.LANG, NonNullBiConsumer.noop()) // No language data
                .setData(ProviderType.LOOT, NonNullBiConsumer.noop()); // No loot table data

        blockBuilderConsumer.accept(builder);

        BlockEntry<B> blockEntry = builder
                .item(BlockItem::new)
                .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop()) // No item model data
                .build()
                .register();
        if (registerReinforcedTint){
            SCBEBlocks.registerReinforcedTintBlock(blockEntry);
        }
        if (addToCreateTab){
            creativeTabItems.add(blockEntry::get);
        }
        return blockEntry;
    }
    public static <B extends Block> BlockEntry<B> registerReinforcedBlock(String name, Function<BlockBehaviour.Properties,B> reinforcedBlock, Consumer<BlockBuilder<B, CreateRegistrate>> blockBuilderConsumer,boolean registerReinforcedTint) {
        return registerReinforcedBlock(name, reinforcedBlock, blockBuilderConsumer, registerReinforcedTint, true);
    }

    public static List<Supplier<ItemLike>> getCreativeTabItems() {
        creativeTabItems.addAll(List.of(
                REINFORCED_STICKY_MECHANICAL_PISTON_BLOCK::get,
                REINFORCED_MECHANICAL_PISTON_BLOCK::get,
                REINFORCED_TRACK::get,
                REINFORCED_GANTRY_CARRIAGE::get
        ));
        addCopperToCreativeTab(REINFORCED_COPPER_SHINGLES);
        addCopperToCreativeTab(REINFORCED_WAXED_COPPER_SHINGLES);
        addCopperToCreativeTab(REINFORCED_COPPER_TILES);
        addCopperToCreativeTab(REINFORCED_WAXED_COPPER_TILES);
        return creativeTabItems;
    }

    public static SCBEBlockModelData createBars(String name, BlockEntry<? extends Block> block, ResourceLocation bars, ResourceLocation edge, ResourceLocation particle){
        return new SCBEBlockModelData(name,block,"该字段对 BARS 不使用，任意占位",Map.of(
                "bars",bars,"edge",edge,"particle",particle
        ),"minecraft:cutout_mipped", CREATE_BARS);
    }

    static {
        // 显式触发 AllPaletteBlocks 类初始化，保证后续 palette 变体可用
//        BlockEntry<ConnectedGlassBlock> frameGlass = AllPaletteBlocks.FRAMED_GLASS; 已经由AllPaletteBlocks.FRAMED_GLASS 引用触发
        registerPaletteStoneBlocks(AllPaletteStoneTypes.DIORITE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.ANDESITE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.GRANITE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.ASURINE,true,true);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.CALCITE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.CRIMSITE,true,true);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.DEEPSLATE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.DRIPSTONE);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.LIMESTONE,true,false);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.OCHRUM,true,true);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.SCORCHIA,true,false);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.SCORIA,true,false);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.TUFF);
        registerPaletteStoneBlocks(AllPaletteStoneTypes.VERIDIUM,true,true);
    }
}
