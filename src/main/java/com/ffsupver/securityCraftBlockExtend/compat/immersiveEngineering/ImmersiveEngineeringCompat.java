package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.EnumMetals;
import blusunrize.immersiveengineering.common.blocks.BlockItemIE;
import blusunrize.immersiveengineering.common.blocks.IEBaseBlock;
import blusunrize.immersiveengineering.common.blocks.IEEntityBlock;
import blusunrize.immersiveengineering.common.blocks.IEStairsBlock;
import blusunrize.immersiveengineering.common.blocks.generic.ScaffoldingBlock;
import blusunrize.immersiveengineering.common.blocks.metal.BasicConnectorBlock;
import blusunrize.immersiveengineering.common.blocks.metal.BlockItemCapacitor;
import blusunrize.immersiveengineering.common.blocks.metal.CapacitorBlockEntity;
import blusunrize.immersiveengineering.common.blocks.metal.MetalScaffoldingType;
import blusunrize.immersiveengineering.common.blocks.wooden.TreatedWoodStyles;
import blusunrize.immersiveengineering.common.config.IEServerConfig;
import blusunrize.immersiveengineering.common.register.IEBlocks;
import com.ffsupver.securityCraftBlockExtend.compat.Mods;
import com.ffsupver.securityCraftBlockExtend.compat.SCBEModCompat;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlock;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedCapacitorBlock.ReinforcedCapacitorBlockEntity;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock.ReinforcedConnectorBlock;
import com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ReinforcedConnectorBlock.ReinforcedConnectorBlockEntity;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockLootData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockModelData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockTagData;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.mojang.datafixers.util.Pair;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blocks.reinforced.BaseReinforcedBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFallingBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedSlabBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedStairsBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;
import java.util.function.*;

import static com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering.ImmersiveEngineeringCompatBlockEntities.*;

public class ImmersiveEngineeringCompat implements SCBEModCompat {
    private static boolean populated;

    private static final List<SCBEBlockModelData> blockModelData = new ArrayList<>();
    private static final List<SCBEBlockLootData> blockLootData = new ArrayList<>();
    private static final List<Supplier<ItemLike>> creativeTabItems = new ArrayList<>();
    private static final List<SCBEBlockTagData> blockTagData = new ArrayList<>();

    public static final ReinforcedBlockEntry REINFORCED_COKE = registerFullSimpleBlock("reinforced_coke", IEBlocks.StoneDecoration.COKE);
    public static final ReinforcedBlockEntry REINFORCED_COKEBRICK = registerFullSimpleBlock("reinforced_cokebrick", IEBlocks.StoneDecoration.COKEBRICK);
    public static final ReinforcedBlockEntry REINFORCED_BLASTBRICK = registerFullSimpleBlock("reinforced_blastbrick", IEBlocks.StoneDecoration.BLASTBRICK);
    public static final ReinforcedBlockEntry REINFORCED_BLASTBRICK_REINFORCED = registerFullSimpleBlock("reinforced_blastbrick_reinforced", IEBlocks.StoneDecoration.BLASTBRICK_REINFORCED);
    public static final ReinforcedBlockEntry REINFORCED_SLAG_BRICK = registerFullVariantsBlock(
            "reinforced_slag_brick", IEBlocks.StoneDecoration.SLAG_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/slag_brick/slag_brick")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_CLINKER_BRICK = registerFullVariantsBlock(
            "reinforced_clinker_brick", IEBlocks.StoneDecoration.CLINKER_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/clinker_brick/clinker_brick")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_CLINKER_BRICK_SILL = registerFullSimpleBlock("reinforced_clinker_brick_sill", IEBlocks.StoneDecoration.CLINKER_BRICK_SILL,"block/reinforced_cube_bottom_top");
    // to do CLINKER_BRICK_QUOIN requires special model
    public static final RegistryObject<ReinforcedFallingBlock> REINFORCED_SLAG_GRAVEL = registerVariantFallingBlock(
            "reinforced_slag_gravel", IEBlocks.StoneDecoration.SLAG_GRAVEL,
            Map.of("all",ImmersiveEngineering.rl("block/stone_decoration/slag_gravel/slag_gravel")),8
    );
    public static final RegistryObject<ReinforcedFallingBlock> REINFORCED_GRIT_SAND = registerVariantFallingBlock(
            "reinforced_grit_sand", IEBlocks.StoneDecoration.GRIT_SAND,
            Map.of("all",ImmersiveEngineering.rl("block/stone_decoration/grit_sand/grit_sand")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_HEMPCRETE = registerFullVariantsBlock(
            "reinforced_hempcrete", IEBlocks.StoneDecoration.HEMPCRETE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/hempcrete/hempcrete")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_HEMPCRETE_BRICK = registerFullVariantsBlock(
            "reinforced_hempcrete_brick", IEBlocks.StoneDecoration.HEMPCRETE_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/hempcrete_brick/hempcrete_brick")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_HEMPCRETE_BRICK_CRACKED = registerFullSimpleBlock("reinforced_hempcrete_brick_cracked", IEBlocks.StoneDecoration.HEMPCRETE_BRICK_CRACKED);
    public static final ReinforcedBlockEntry REINFORCED_HEMPCRETE_CHISELED = registerFullSimpleBlock("reinforced_hempcrete_chiseled", IEBlocks.StoneDecoration.HEMPCRETE_CHISELED);
    public static final ReinforcedBlockEntry REINFORCED_HEMPCRETE_PILLAR = registerFullSimpleBlock("reinforced_hempcrete_pillar", IEBlocks.StoneDecoration.HEMPCRETE_PILLAR,"block/reinforced_cube_bottom_top");
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE = registerFullVariantsBlock(
            "reinforced_concrete", IEBlocks.StoneDecoration.CONCRETE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete/concrete")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_BRICK = registerFullVariantsBlock(
            "reinforced_concrete_brick", IEBlocks.StoneDecoration.CONCRETE_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete_brick/concrete_brick")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_BRICK_CRACKED = registerFullSimpleBlock("reinforced_concrete_brick_cracked", IEBlocks.StoneDecoration.CONCRETE_BRICK_CRACKED);
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_CHISELED = registerFullSimpleBlock("reinforced_concrete_chiseled", IEBlocks.StoneDecoration.CONCRETE_CHISELED);
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_PILLAR = registerFullSimpleBlock("reinforced_concrete_pillar", IEBlocks.StoneDecoration.CONCRETE_PILLAR,"block/reinforced_cube_bottom_top");
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_TILE = registerFullVariantsBlock(
            "reinforced_concrete_tile", IEBlocks.StoneDecoration.CONCRETE_TILE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete_tile/concrete_tile")),8
    );
    public static final ReinforcedBlockEntry REINFORCED_CONCRETE_LEADED = registerFullSimpleBlock("reinforced_concrete_leaded", IEBlocks.StoneDecoration.CONCRETE_LEADED);
    public static final ReinforcedBlockEntry REINFORCED_INSULATING_GLASS = registerFullSimpleBlock("reinforced_insulating_glass", IEBlocks.StoneDecoration.INSULATING_GLASS,"block/reinforced_cube_all","minecraft:translucent");
    public static final ReinforcedBlockEntry REINFORCED_SLAG_GLASS = registerFullSimpleBlock("reinforced_slag_glass", IEBlocks.StoneDecoration.SLAG_GLASS,"block/reinforced_cube_all","minecraft:translucent");
    public static final ReinforcedBlockEntry REINFORCED_ALLOYBRICK = registerFullSimpleBlock("reinforced_alloybrick", IEBlocks.StoneDecoration.ALLOYBRICK);
    public static final ReinforcedBlockEntry REINFORCED_DUROPLAST = registerFullSimpleBlock("reinforced_duroplast", IEBlocks.StoneDecoration.DUROPLAST,"block/reinforced_cube_all","minecraft:translucent");

    public static final Map<EnumMetals,ReinforcedBlockEntry> METAL_ORES = new HashMap<>();
    public static final Map<EnumMetals,ReinforcedBlockEntry> METAL_DEEPSLATE_ORES = new HashMap<>();
    public static final Map<EnumMetals,ReinforcedBlockEntry> METAL_RAW_ORES = new HashMap<>();
    public static final Map<EnumMetals,ReinforcedBlockEntry> METAL_STORAGES = new HashMap<>();
    public static final Map<EnumMetals,ReinforcedBlockEntry> METAL_SHEETMETALS = new HashMap<>();
    private static void registerMetalBlocks(){
        for (EnumMetals metal : EnumMetals.values()) {
            String name = metal.tagName();
            if (metal.shouldAddOre()){
                METAL_ORES.put(metal, registerFullSimpleBlock("reinforced_ore_" +name, IEBlocks.Metals.ORES.get(metal)));
                METAL_DEEPSLATE_ORES.put(metal, registerFullSimpleBlock("reinforced_deepslate_ore_" +name, IEBlocks.Metals.DEEPSLATE_ORES.get(metal)));
                METAL_RAW_ORES.put(metal, registerFullSimpleBlock("reinforced_raw_block_" +name, IEBlocks.Metals.RAW_ORES.get(metal)));
            }
            if (!metal.isVanillaMetal()){
                ReinforcedBlockEntry storageBlock;
                if (metal.equals(EnumMetals.URANIUM)){
                    storageBlock = registerFullSimpleBlock("reinforced_storage_" + name, IEBlocks.Metals.STORAGE.get(metal),"block/reinforced_cube_bottom_top");
                }else {
                    storageBlock = registerFullSimpleBlock("reinforced_storage_" + name, IEBlocks.Metals.STORAGE.get(metal));
                }
                METAL_STORAGES.put(metal, storageBlock);
            }
            METAL_SHEETMETALS.put(metal, registerFullSimpleBlock("reinforced_sheetmetal_" + name, IEBlocks.Metals.SHEETMETAL.get(metal)));
        }
    }

    public static final Map<TreatedWoodStyles,ReinforcedBlockEntry> TREATED_WOODS = new HashMap<>();

    private static void registerTreatedWoods(){
        for(TreatedWoodStyles style : TreatedWoodStyles.values()) {
            ReinforcedBlockEntry reinforcedWood = registerFullSimpleBlock("reinforced_treated_wood_" + style.name().toLowerCase(Locale.US),IEBlocks.WoodenDecoration.TREATED_WOOD.get(style),"block/reinforced_cube_all",null,false);
            TREATED_WOODS.put(style, reinforcedWood);
        }

    }

    public static final Map<DyeColor,ReinforcedBlockEntry> SHEETMETAL_COLORED = new HashMap<>();
    private static void registerSheetmetalColored(){
        for (DyeColor color : DyeColor.values()){
            IEBlocks.BlockEntry<IEBaseBlock> original = IEBlocks.MetalDecoration.COLORED_SHEETMETAL.get(color);
            ReinforcedBlockEntry reinforcedSheetmetalC = registerFullSimpleBlock(reinforcedName(original),original);
            SHEETMETAL_COLORED.put(color, reinforcedSheetmetalC);
        }
    }

    public static final Map<MetalScaffoldingType,ReinforcedBlockEntry> STEEL_SCAFFOLDING = new HashMap<>();
    public static final Map<MetalScaffoldingType,ReinforcedBlockEntry> ALU_SCAFFOLDING = new HashMap<>();
    private static void registerMetalScaffoldings(String metal, Map<MetalScaffoldingType,ReinforcedBlockEntry> map, Map<MetalScaffoldingType, IEBlocks.BlockEntry<ScaffoldingBlock>> originalMap){
        for (MetalScaffoldingType type : MetalScaffoldingType.values()) {
            String originalName = metal + "_scaffolding_" + type.name().toLowerCase(Locale.ENGLISH);
            String name = "reinforced_" + originalName;
            IEBlocks.BlockEntry<ScaffoldingBlock> original = originalMap.get(type);

            RegistryObject<ReinforcedScaffoldingBlock> reinforcedScaffolding = registerReinforcedDevice(
                    name,
                    p -> new ReinforcedScaffoldingBlock(p, original::get),
                    SCBEBlocks.reinforcedCopySupplier(original::get, UnaryOperator.identity()),
                    true,
                    reg -> blockModelData.add(new SCBEBlockModelData(
                            name, reg, "block/reinforced_cube_bottom_top",
                            Map.of("parentId", original.getId()),
                            "minecraft:cutout",
                            SCBEBlockModelData.BlockType.SIMPLE))
            );
            map.put(type, new ReinforcedBlockEntry(original, reinforcedScaffolding));
        }
    }

    public static final Map<ReinforcedBlockEntry,RegistryObject<? extends Block>> STAIRS = new HashMap<>();
    public static final Map<ReinforcedBlockEntry,RegistryObject<? extends Block>> SLABS = new HashMap<>();

    private static void registerStairs(ReinforcedBlockEntry fullBlock, BiFunction<ReinforcedBlockEntry,IEBlocks.BlockEntry<IEStairsBlock>,RegistryObject<? extends Block>> stairCreator) {
        IEBlocks.BlockEntry<IEStairsBlock> originalStair = IEBlocks.TO_STAIRS.get(fullBlock.getOriginalBlock().getId());
        if (originalStair!=null){
            STAIRS.put(fullBlock, stairCreator.apply(fullBlock,originalStair));
        }
    }
    private static void registerStairs(Collection<ReinforcedBlockEntry> fullBlocks, BiFunction<ReinforcedBlockEntry,IEBlocks.BlockEntry<IEStairsBlock>,RegistryObject<? extends Block>> stairCreator){
        for (ReinforcedBlockEntry fullBlock : fullBlocks){
            registerStairs(fullBlock, stairCreator);
        }
    }
    private static void registerSlabs(ReinforcedBlockEntry fullBlock, BiFunction<ReinforcedBlockEntry,IEBlocks.BlockEntry<SlabBlock>,RegistryObject<? extends Block>> stairCreator) {
        IEBlocks.BlockEntry<SlabBlock> originalStair = IEBlocks.TO_SLAB.get(fullBlock.getOriginalBlock().getId());
        if (originalStair!=null){
            SLABS.put(fullBlock, stairCreator.apply(fullBlock,originalStair));
        }
    }
    private static void registerSlabs(Collection<ReinforcedBlockEntry> fullBlocks, BiFunction<ReinforcedBlockEntry,IEBlocks.BlockEntry<SlabBlock>,RegistryObject<? extends Block>> stairCreator){
        for (ReinforcedBlockEntry fullBlock : fullBlocks){
            registerSlabs(fullBlock, stairCreator);
        }
    }


    public static final RegistryObject<ReinforcedCapacitorBlock> REINFORCED_CAPACITOR_HV = registerReinforcedCapacitor("reinforced_capacitor_hv",IEBlocks.MetalDevices.CAPACITOR_HV,()->REINFORCED_CAPACITOR_HV_ENTITY,IEServerConfig.MACHINES.hvCapConfig);
    public static final RegistryObject<ReinforcedCapacitorBlock> REINFORCED_CAPACITOR_MV = registerReinforcedCapacitor("reinforced_capacitor_mv",IEBlocks.MetalDevices.CAPACITOR_MV,()->REINFORCED_CAPACITOR_MV_ENTITY,IEServerConfig.MACHINES.mvCapConfig);
    public static final RegistryObject<ReinforcedCapacitorBlock> REINFORCED_CAPACITOR_LV = registerReinforcedCapacitor("reinforced_capacitor_lv",IEBlocks.MetalDevices.CAPACITOR_LV,()->REINFORCED_CAPACITOR_LV_ENTITY,IEServerConfig.MACHINES.lvCapConfig);
    private static RegistryObject<ReinforcedCapacitorBlock> registerReinforcedCapacitor(String name, IEBlocks.BlockEntry<IEEntityBlock<CapacitorBlockEntity>> originalBlock,Supplier<RegistryObject<BlockEntityType<ReinforcedCapacitorBlockEntity>>> entityType,IEServerConfig.Machines.CapacitorConfig capConfig){
        return registerReinforcedDevice(
                name,
                p -> new ReinforcedCapacitorBlock(originalBlock::get, entityType.get(), p),
                SCBEBlocks.reinforcedCopySupplier(originalBlock::get, UnaryOperator.identity()),
                reg -> () -> new BlockItemCapacitor(reg.get(), capConfig),
                false,
                null
        );
    }
    public static final Map<Pair<String,Boolean>,RegistryObject<ReinforcedConnectorBlock<?>>> REINFORCED_ENERGY_CONNECTORS = new HashMap<>();
    private static void registerReinforcedConnectors(){
        registerReinforcedConnector("LV",true,()-> REINFORCED_ENERGY_CONNECTOR_LV_ENTITY_RELAY);
        registerReinforcedConnector("LV",false,()-> REINFORCED_ENERGY_CONNECTOR_LV_ENTITY);
        registerReinforcedConnector("MV",true,()-> REINFORCED_ENERGY_CONNECTOR_MV_ENTITY_RELAY);
        registerReinforcedConnector("MV",false,()-> REINFORCED_ENERGY_CONNECTOR_MV_ENTITY);
        registerReinforcedConnector("HV",true,()-> REINFORCED_ENERGY_CONNECTOR_HV_ENTITY_RELAY);
        registerReinforcedConnector("HV",false,()-> REINFORCED_ENERGY_CONNECTOR_HV_ENTITY);
    }
    private static RegistryObject<ReinforcedConnectorBlock<?>> registerReinforcedConnector(String type, boolean relay, Supplier<RegistryObject<BlockEntityType<ReinforcedConnectorBlockEntity>>> entityType){
        String name = "reinforced_connector_" + type.toLowerCase(Locale.US) + (relay ? "_relay" : "");
        IEBlocks.BlockEntry<BasicConnectorBlock<?>> originalBlock =
                IEBlocks.Connectors.getEnergyConnector(type, relay);

        RegistryObject<ReinforcedConnectorBlock<?>> reg = registerReinforcedDevice(
                name,
                p -> new ReinforcedConnectorBlock<>(p, entityType.get(), originalBlock::get),
                SCBEBlocks.reinforcedCopySupplier(originalBlock::get, UnaryOperator.identity()),
                r -> () -> new BlockItemIE(r.get()),
                true,
                null
        );
        REINFORCED_ENERGY_CONNECTORS.put(Pair.of(type, relay), reg);
        return reg;
    }

    @Override
    public String getModId() {
        return Mods.ModIds.IMMERSIVE_ENGINEERING.ModId;
    }

    @Override
    public void init(IEventBus eventBus) {
        eventBus.addListener(EventPriority.HIGH,ImmersiveEngineeringCompat::onRegister);
        ImmersiveEngineeringCompatBlockEntities.register(eventBus);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ImmersiveEngineeringCompatClient.register(eventBus));
    }
    private static void onRegister(RegisterEvent registerEvent){
        if (populated) return;
        if (!registerEvent.getRegistryKey().equals(ForgeRegistries.Keys.BLOCKS)) return;

        registerMetalBlocks();
        registerTreatedWoods();
        registerSheetmetalColored();
        registerReinforcedConnectors();
        registerMetalScaffoldings("alu",ALU_SCAFFOLDING,IEBlocks.MetalDecoration.ALU_SCAFFOLDING);
        registerMetalScaffoldings("steel",STEEL_SCAFFOLDING,IEBlocks.MetalDecoration.STEEL_SCAFFOLDING);

        // stairs
        Map<ReinforcedBlockEntry,ResourceLocation> stoneDecorationsBaseBlocks = Map.of(
                REINFORCED_SLAG_BRICK,ImmersiveEngineering.rl("block/stone_decoration/slag_brick/slag_brick"),
                REINFORCED_CLINKER_BRICK,ImmersiveEngineering.rl("block/stone_decoration/clinker_brick/clinker_brick"),
                REINFORCED_HEMPCRETE,ImmersiveEngineering.rl("block/stone_decoration/hempcrete/hempcrete"),
                REINFORCED_HEMPCRETE_BRICK,ImmersiveEngineering.rl("block/stone_decoration/hempcrete_brick/hempcrete_brick"),
                REINFORCED_CONCRETE,ImmersiveEngineering.rl("block/stone_decoration/concrete/concrete"),
                REINFORCED_CONCRETE_BRICK,ImmersiveEngineering.rl("block/stone_decoration/concrete_brick/concrete_brick"),
                REINFORCED_CONCRETE_TILE,ImmersiveEngineering.rl("block/stone_decoration/concrete_tile/concrete_tile")
        );
        registerStairs(stoneDecorationsBaseBlocks.keySet(),(f,originalStair)-> registerVariantStair(
                reinforcedName(originalStair),originalStair,
                true, 8,
                Map.of("all",stoneDecorationsBaseBlocks.get(f))
        ));
        registerStairs(REINFORCED_CONCRETE_LEADED, (f,originalStair)-> registerSimpleStair(reinforcedName(originalStair), originalStair, true));

        registerStairs(TREATED_WOODS.values(),(f,originalStair)->registerSimpleStair(reinforcedName(originalStair), originalStair, false));

        registerStairs(ALU_SCAFFOLDING.values(),(f,originalStair)->registerSimpleStair(reinforcedName(originalStair), originalStair, true,"minecraft:cutout"));
        registerStairs(STEEL_SCAFFOLDING.values(),(f,originalStair)->registerSimpleStair(reinforcedName(originalStair), originalStair, true,"minecraft:cutout"));

        // slabs
        registerSlabs(stoneDecorationsBaseBlocks.keySet(),(f,originalSlab)-> registerVariantSlab(
                reinforcedName(originalSlab),originalSlab,
                true, 8,
                Map.of("all",stoneDecorationsBaseBlocks.get(f))
        ));
        List<ReinforcedBlockEntry> slabBaseBlocks = List.of(
                REINFORCED_COKE,
                REINFORCED_COKEBRICK,REINFORCED_BLASTBRICK,REINFORCED_BLASTBRICK_REINFORCED,REINFORCED_ALLOYBRICK,
                REINFORCED_CONCRETE_LEADED
        );
        registerSlabs(slabBaseBlocks,(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true));
        registerSlabs(REINFORCED_INSULATING_GLASS,(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true,"minecraft:translucent"));

        registerSlabs(TREATED_WOODS.values(),(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, false));
        registerSlabs(SHEETMETAL_COLORED.values(),(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true));
        registerSlabs(METAL_SHEETMETALS.values(),(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true));
        registerSlabs(METAL_STORAGES.values(),(f,originalSlab)-> registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true));

        registerSlabs(ALU_SCAFFOLDING.values(),(rf,originalSlab)->registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true,"minecraft:cutout"));
        registerSlabs(STEEL_SCAFFOLDING.values(),(rf,originalSlab)->registerSimpleSlab(reinforcedName(originalSlab), originalSlab, true,"minecraft:cutout"));

        populated = true;
    }

    @Override
    public List<SCBEBlockModelData> getBlockModelData() {
        return blockModelData;
    }

    @Override
    public List<SCBEBlockLootData> getBlockLootData() {
        return blockLootData;
    }

    @Override
    public List<Supplier<ItemLike>> getCreativeTabItems() {
        return creativeTabItems;
    }

    @Override
    public List<SCBEBlockTagData> getBlockTagData() {
        return blockTagData;
    }


    private static void addSimpleModel(String name,RegistryObject<? extends Block> reinforcedBlock,String parentModel,ResourceLocation parentId,String renderType){
        blockModelData.add(new SCBEBlockModelData(name,reinforcedBlock,parentModel, Map.of("parentId",parentId),renderType, SCBEBlockModelData.BlockType.SIMPLE));
    }
    private static void addVariantsModel(String name,RegistryObject<? extends Block> reinforcedBlock,String parentModel,Map<String, ResourceLocation> textures,int variantCount){
        for (int i = 0; i < variantCount; i++){
            Map<String, ResourceLocation> texturesV = new HashMap<>();
            for (String key : textures.keySet()){
                ResourceLocation t = textures.get(key);
                texturesV.put(key, ResourceLocation.tryBuild(t.getNamespace(),t.getPath() + i));
            }
            blockModelData.add(new SCBEBlockModelData(name+i, reinforcedBlock, parentModel, texturesV));
        }
    }


    private static RegistryObject<ReinforcedFallingBlock> registerFallingBlock(String name, IEBlocks.BlockEntry<? extends Block> block) {
        RegistryObject<ReinforcedFallingBlock> reinforcedBlock = SCBEBlocks.registerReinforcedBlock(
                name,
                p->new ReinforcedFallingBlock(p,block.get()),SCBEBlocks.reinforcedCopySupplier(block::get, UnaryOperator.identity()),
                SCBEBlocks.BLOCKS
        );
        SCBEBlocks.registerReinforcedBlockMapping(reinforcedBlock,reinforcedBlock);
        blockLootData.add(SCBEBlockLootData.dropSelf(reinforcedBlock));
        creativeTabItems.add(reinforcedBlock::get);
        blockTagData.add(new SCBEBlockTagData.Builder(reinforcedBlock).reinforced().add(BlockTags.MINEABLE_WITH_SHOVEL).build());
        return reinforcedBlock;
    }
    private static RegistryObject<ReinforcedFallingBlock> registerVariantFallingBlock(String name, IEBlocks.BlockEntry<? extends Block> block,Map<String, ResourceLocation> textures,int variantCount) {
        RegistryObject<ReinforcedFallingBlock> reinforcedBlock = registerFallingBlock(name, block);
        addVariantsModel(name,reinforcedBlock,"block/reinforced_cube_all",textures,variantCount);
        return reinforcedBlock;
    }
    private static ReinforcedBlockEntry registerFullBlock(String name, IEBlocks.BlockEntry<? extends Block> block,boolean pickaxe){
        RegistryObject<BaseReinforcedBlock> reinforcedBlock = SCBEBlocks.reinforcedBlock(name, block::get,SCBEBlocks.BLOCKS);
        blockLootData.add(SCBEBlockLootData.dropSelf(reinforcedBlock));
        creativeTabItems.add(reinforcedBlock::get);
        blockTagData.add(pickaxe ?
                SCBEBlockTagData.mineWithPickaxe(reinforcedBlock::get) :
                new SCBEBlockTagData.Builder(reinforcedBlock).add(BlockTags.MINEABLE_WITH_AXE).reinforced().build()
        );
        return new ReinforcedBlockEntry(block, reinforcedBlock);
    }
    private static ReinforcedBlockEntry registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block,String parentModel,String renderType,boolean pickaxe) {
        ReinforcedBlockEntry reinforcedBlock = registerFullBlock(name, block, pickaxe);
        addSimpleModel(name,reinforcedBlock.getReinforcedBlock(),parentModel,block.getId(),renderType);
        return reinforcedBlock;
    }
    private static ReinforcedBlockEntry registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block,String parentModel,String renderType) {
        return registerFullSimpleBlock(name, block, parentModel, renderType, true);
    }
    private static ReinforcedBlockEntry registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block,String parentModel) {
        return registerFullSimpleBlock(name, block, parentModel, null);
    }
    private static ReinforcedBlockEntry registerFullVariantsBlock(String name, IEBlocks.BlockEntry<? extends Block> block, String parentModel, Map<String, ResourceLocation> textures,int variantCount){
        ReinforcedBlockEntry reinforcedBlock = registerFullBlock(name, block,true);
        addVariantsModel(name,reinforcedBlock.getReinforcedBlock(),parentModel,textures,variantCount);
        return reinforcedBlock;
    }
    private static ReinforcedBlockEntry registerFullVariantsBlock(String name, IEBlocks.BlockEntry<? extends Block> block, Map<String, ResourceLocation> textures,int variantCount) {
        return registerFullVariantsBlock(name, block, "block/reinforced_cube_all", textures, variantCount);
    }
    private static ReinforcedBlockEntry registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block) {
        return registerFullSimpleBlock(name, block, "block/reinforced_cube_all");
    }

    private static RegistryObject<ReinforcedStairsBlock> registerStair(String name, IEBlocks.BlockEntry<IEStairsBlock> originalStair,boolean pickaxe){
        RegistryObject<ReinforcedStairsBlock> reinforcedStair = SCBEBlocks.registerReinforcedBlock(name,p->new ReinforcedStairsBlock(p,originalStair::get),SCBEBlocks.reinforcedCopySupplier(originalStair::get,UnaryOperator.identity()),SCBEBlocks.BLOCKS);
        SCBEBlocks.registerReinforcedBlockMapping(reinforcedStair,reinforcedStair);
        blockLootData.add(SCBEBlockLootData.dropSelf(reinforcedStair));
        creativeTabItems.add(reinforcedStair::get);
        blockTagData.add(pickaxe ?
                SCBEBlockTagData.mineWithPickaxe(reinforcedStair::get) :
                new SCBEBlockTagData.Builder(reinforcedStair).add(BlockTags.MINEABLE_WITH_AXE).reinforced().build()
        );
        return reinforcedStair;
    }
    private static RegistryObject<ReinforcedStairsBlock> registerSimpleStair(String name, IEBlocks.BlockEntry<IEStairsBlock> originalStair,boolean pickaxe,String renderType) {
        RegistryObject<ReinforcedStairsBlock> reinforcedStair = registerStair(name, originalStair, pickaxe);
        blockModelData.add(new SCBEBlockModelData(name,reinforcedStair,"不使用",Map.of("parentId",originalStair.getId()),renderType,SCBEBlockModelData.BlockType.STAIRS));
        return reinforcedStair;
    }
    private static RegistryObject<ReinforcedStairsBlock> registerSimpleStair(String name, IEBlocks.BlockEntry<IEStairsBlock> originalStair,boolean pickaxe) {
        return registerSimpleStair(name, originalStair, pickaxe, null);
    }
    private static RegistryObject<ReinforcedStairsBlock> registerVariantStair(String name, IEBlocks.BlockEntry<IEStairsBlock> originalStair,boolean pickaxe,int variantCount,Map<String, ResourceLocation> textures) {
        RegistryObject<ReinforcedStairsBlock> reinforcedStair = registerStair(name, originalStair, pickaxe);
        for (int i = 0; i < variantCount; i++) {
            Map<String, ResourceLocation> texturesV = new HashMap<>();
            for (String key : textures.keySet()) {
                ResourceLocation t = textures.get(key);
                texturesV.put(key, ResourceLocation.tryBuild(t.getNamespace(), t.getPath() + i));
            }
            blockModelData.add(new SCBEBlockModelData(name+i,reinforcedStair,"不使用",texturesV, SCBEBlockModelData.BlockType.STAIRS));
        }
        return reinforcedStair;
    }

    private static RegistryObject<ReinforcedSlabBlock> registerSlab(String name, IEBlocks.BlockEntry<SlabBlock> originalSlab, boolean pickaxe){
        RegistryObject<ReinforcedSlabBlock> reinforcedSlab = SCBEBlocks.registerReinforcedBlock(name,p->new ReinforcedSlabBlock(p,originalSlab::get),SCBEBlocks.reinforcedCopySupplier(originalSlab::get,UnaryOperator.identity()),SCBEBlocks.BLOCKS);
        SCBEBlocks.registerReinforcedBlockMapping(reinforcedSlab,reinforcedSlab);
        blockLootData.add(new SCBEBlockLootData(reinforcedSlab, SCBEBlockLootData.BlockLootType.SLAB));
        creativeTabItems.add(reinforcedSlab::get);
        blockTagData.add(pickaxe ?
                SCBEBlockTagData.mineWithPickaxe(reinforcedSlab::get) :
                new SCBEBlockTagData.Builder(reinforcedSlab).add(BlockTags.MINEABLE_WITH_AXE).reinforced().build()
        );
        return reinforcedSlab;
    }
    private static RegistryObject<ReinforcedSlabBlock> registerSimpleSlab(String name, IEBlocks.BlockEntry<SlabBlock> originalSlab,boolean pickaxe,String renderType) {
        RegistryObject<ReinforcedSlabBlock> reinforcedSlab = registerSlab(name, originalSlab, pickaxe);
        blockModelData.add(new SCBEBlockModelData(name,reinforcedSlab,"不使用",Map.of("parentId",originalSlab.getId()),renderType , SCBEBlockModelData.BlockType.SLAB));
        return reinforcedSlab;
    }
    private static RegistryObject<ReinforcedSlabBlock> registerSimpleSlab(String name, IEBlocks.BlockEntry<SlabBlock> originalSlab,boolean pickaxe) {
        return registerSimpleSlab(name, originalSlab, pickaxe, null);
    }
    private static RegistryObject<ReinforcedSlabBlock> registerVariantSlab(String name, IEBlocks.BlockEntry<SlabBlock> originalSlab,boolean pickaxe,int variantCount,Map<String, ResourceLocation> textures) {
        RegistryObject<ReinforcedSlabBlock> reinforcedSlab = registerSlab(name, originalSlab, pickaxe);
        for (int i = 0; i < variantCount; i++) {
            Map<String, ResourceLocation> texturesV = new HashMap<>();
            for (String key : textures.keySet()) {
                ResourceLocation t = textures.get(key);
                texturesV.put(key, ResourceLocation.tryBuild(t.getNamespace(), t.getPath() + i));
            }
            blockModelData.add(new SCBEBlockModelData(name+i,reinforcedSlab,"不使用",texturesV, SCBEBlockModelData.BlockType.SLAB));
        }
        return reinforcedSlab;
    }

    private static <B extends Block & IReinforcedBlock> RegistryObject<B> registerReinforcedDevice(
            String name,
            Function<BlockBehaviour.Properties, ? extends B> constructor,
            Supplier<BlockBehaviour.Properties> properties,
            Function<RegistryObject<B>, Supplier<BlockItem>> itemConstructor,
            boolean addLoot,
            Consumer<RegistryObject<B>> postRegister) {

        RegistryObject<B> reg = SCBEBlocks.registerBlock(
                name, constructor, properties, SCBEBlocks.BLOCKS, itemConstructor);

        SCBEBlocks.registerReinforcedTintBlock(reg);
        SCBEBlocks.registerReinforcedBlockMapping(reg, reg);
        blockTagData.add(SCBEBlockTagData.mineWithPickaxe(reg::get));
        if (addLoot) {
            blockLootData.add(SCBEBlockLootData.dropSelf(reg));
        }
        if (postRegister != null) {
            postRegister.accept(reg);
        }
        creativeTabItems.add(reg::get);
        return reg;
    }

    private static <B extends Block & IReinforcedBlock> RegistryObject<B> registerReinforcedDevice(
            String name,
            Function<BlockBehaviour.Properties, ? extends B> constructor,
            Supplier<BlockBehaviour.Properties> properties,
            boolean addLoot,
            Consumer<RegistryObject<B>> postRegister) {
        return registerReinforcedDevice(
                name, constructor, properties,
                reg -> () -> new BlockItem(reg.get(), new Item.Properties()),
                addLoot, postRegister);
    }

    private static String reinforcedName(IEBlocks.BlockEntry<? extends Block> original){
        return "reinforced_" + original.getId().getPath();
    }

    public static class ReinforcedBlockEntry{
        private final IEBlocks.BlockEntry<? extends Block> originalBlock;
        private final RegistryObject<? extends Block> reinforcedBlock;

        private ReinforcedBlockEntry(IEBlocks.BlockEntry<? extends Block> originalBlock, RegistryObject<? extends Block> reinforcedBlock) {
            this.originalBlock = originalBlock;
            this.reinforcedBlock = reinforcedBlock;
        }

        public IEBlocks.BlockEntry<? extends Block> getOriginalBlock() {
            return originalBlock;
        }

        public RegistryObject<? extends Block> getReinforcedBlock() {
            return reinforcedBlock;
        }
    }
}
