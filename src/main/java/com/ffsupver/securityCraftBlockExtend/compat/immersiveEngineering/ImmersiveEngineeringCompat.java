package com.ffsupver.securityCraftBlockExtend.compat.immersiveEngineering;

import blusunrize.immersiveengineering.ImmersiveEngineering;
import blusunrize.immersiveengineering.api.EnumMetals;
import blusunrize.immersiveengineering.common.register.IEBlocks;
import com.ffsupver.securityCraftBlockExtend.compat.Mods;
import com.ffsupver.securityCraftBlockExtend.compat.SCBEModCompat;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockLootData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockModelData;
import com.ffsupver.securityCraftBlockExtend.dataGen.SCBEBlockTagData;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import net.geforcemods.securitycraft.blocks.reinforced.BaseReinforcedBlock;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedFallingBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ImmersiveEngineeringCompat implements SCBEModCompat {
    private static boolean populated;

    private static final List<SCBEBlockModelData> blockModelData = new ArrayList<>();
    private static final List<SCBEBlockLootData> blockLootData = new ArrayList<>();
    private static final List<Supplier<ItemLike>> creativeTabItems = new ArrayList<>();
    private static final List<SCBEBlockTagData> blockTagData = new ArrayList<>();

    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_COKEBRICK = registerFullSimpleBlock("reinforced_cokebrick", IEBlocks.StoneDecoration.COKEBRICK);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_BLASTBRICK = registerFullSimpleBlock("reinforced_blastbrick", IEBlocks.StoneDecoration.BLASTBRICK);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_BLASTBRICK_REINFORCED = registerFullSimpleBlock("reinforced_blastbrick_reinforced", IEBlocks.StoneDecoration.BLASTBRICK_REINFORCED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_SLAG_BRICK = registerFullVariantsBlock(
            "reinforced_slag_brick", IEBlocks.StoneDecoration.SLAG_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/slag_brick/slag_brick")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CLINKER_BRICK = registerFullVariantsBlock(
            "reinforced_clinker_brick", IEBlocks.StoneDecoration.CLINKER_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/clinker_brick/clinker_brick")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CLINKER_BRICK_SILL = registerFullSimpleBlock("reinforced_clinker_brick_sill", IEBlocks.StoneDecoration.CLINKER_BRICK_SILL,"block/reinforced_cube_bottom_top");
    // to do CLINKER_BRICK_QUOIN requires special model
    public static final RegistryObject<ReinforcedFallingBlock> REINFORCED_SLAG_GRAVEL = registerVariantFallingBlock(
            "reinforced_slag_gravel", IEBlocks.StoneDecoration.SLAG_GRAVEL,
            Map.of("all",ImmersiveEngineering.rl("block/stone_decoration/slag_gravel/slag_gravel")),8
    );
    public static final RegistryObject<ReinforcedFallingBlock> REINFORCED_GRIT_SAND = registerVariantFallingBlock(
            "reinforced_grit_sand", IEBlocks.StoneDecoration.GRIT_SAND,
            Map.of("all",ImmersiveEngineering.rl("block/stone_decoration/grit_sand/grit_sand")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_HEMPCRETE = registerFullVariantsBlock(
            "reinforced_hempcrete", IEBlocks.StoneDecoration.HEMPCRETE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/hempcrete/hempcrete")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_HEMPCRETE_BRICK = registerFullVariantsBlock(
            "reinforced_hempcrete_brick", IEBlocks.StoneDecoration.HEMPCRETE_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/hempcrete_brick/hempcrete_brick")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_HEMPCRETE_BRICK_CRACKED = registerFullSimpleBlock("reinforced_hempcrete_brick_cracked", IEBlocks.StoneDecoration.HEMPCRETE_BRICK_CRACKED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_HEMPCRETE_CHISELED = registerFullSimpleBlock("reinforced_hempcrete_chiseled", IEBlocks.StoneDecoration.HEMPCRETE_CHISELED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_HEMPCRETE_PILLAR = registerFullSimpleBlock("reinforced_hempcrete_pillar", IEBlocks.StoneDecoration.HEMPCRETE_PILLAR,"block/reinforced_cube_bottom_top");
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE = registerFullVariantsBlock(
            "reinforced_concrete", IEBlocks.StoneDecoration.CONCRETE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete/concrete")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_BRICK = registerFullVariantsBlock(
            "reinforced_concrete_brick", IEBlocks.StoneDecoration.CONCRETE_BRICK,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete_brick/concrete_brick")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_BRICK_CRACKED = registerFullSimpleBlock("reinforced_concrete_brick_cracked", IEBlocks.StoneDecoration.CONCRETE_BRICK_CRACKED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_CHISELED = registerFullSimpleBlock("reinforced_concrete_chiseled", IEBlocks.StoneDecoration.CONCRETE_CHISELED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_PILLAR = registerFullSimpleBlock("reinforced_concrete_pillar", IEBlocks.StoneDecoration.CONCRETE_PILLAR,"block/reinforced_cube_bottom_top");
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_TILE = registerFullVariantsBlock(
            "reinforced_concrete_tile", IEBlocks.StoneDecoration.CONCRETE_TILE,
            Map.of("all", ImmersiveEngineering.rl("block/stone_decoration/concrete_tile/concrete_tile")),8
    );
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_CONCRETE_LEADED = registerFullSimpleBlock("reinforced_concrete_leaded", IEBlocks.StoneDecoration.CONCRETE_LEADED);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_INSULATING_GLASS = registerFullSimpleBlock("reinforced_insulating_glass", IEBlocks.StoneDecoration.INSULATING_GLASS,"block/reinforced_cube_all","minecraft:translucent");
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_SLAG_GLASS = registerFullSimpleBlock("reinforced_slag_glass", IEBlocks.StoneDecoration.SLAG_GLASS,"block/reinforced_cube_all","minecraft:translucent");
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_ALLOYBRICK = registerFullSimpleBlock("reinforced_alloybrick", IEBlocks.StoneDecoration.ALLOYBRICK);
    public static final RegistryObject<BaseReinforcedBlock> REINFORCED_DUROPLAST = registerFullSimpleBlock("reinforced_duroplast", IEBlocks.StoneDecoration.DUROPLAST,"block/reinforced_cube_all","minecraft:translucent");

    public static final Map<EnumMetals,RegistryObject<? extends Block>> METAL_ORES = new HashMap<>();
    public static final Map<EnumMetals,RegistryObject<? extends Block>> METAL_DEEPSLATE_ORES = new HashMap<>();
    public static final Map<EnumMetals,RegistryObject<? extends Block>> METAL_RAW_ORES = new HashMap<>();
    public static final Map<EnumMetals,RegistryObject<? extends Block>> METAL_STORAGES = new HashMap<>();
    public static final Map<EnumMetals,RegistryObject<? extends Block>> METAL_SHEETMETALS = new HashMap<>();
    private static void registerMetalBlocks(){
        for (EnumMetals metal : EnumMetals.values()) {
            String name = metal.tagName();
//            System.out.println("MTRegistering " + name + " blocks " + IEBlocks.Metals.ORES.get(metal)+" L "+IEBlocks.Metals.STORAGE);
            if (metal.shouldAddOre()){
                METAL_ORES.put(metal, registerFullSimpleBlock("reinforced_ore_" +name, IEBlocks.Metals.ORES.get(metal)));
                METAL_DEEPSLATE_ORES.put(metal, registerFullSimpleBlock("reinforced_deepslate_ore_" +name, IEBlocks.Metals.DEEPSLATE_ORES.get(metal)));
                METAL_RAW_ORES.put(metal, registerFullSimpleBlock("reinforced_raw_block_" +name, IEBlocks.Metals.RAW_ORES.get(metal)));
            }
            if (!metal.isVanillaMetal()){
                RegistryObject<BaseReinforcedBlock> storageBlock;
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
    @Override
    public String getModId() {
        return Mods.ModIds.IMMERSIVE_ENGINEERING.ModId;
    }

    @Override
    public void init(IEventBus eventBus) {
        eventBus.addListener(EventPriority.HIGH,ImmersiveEngineeringCompat::onRegister);
    }
    private static void onRegister(RegisterEvent registerEvent){
        if (populated) return;
        if (!registerEvent.getRegistryKey().equals(ForgeRegistries.Keys.BLOCKS)) return;

        registerMetalBlocks();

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
    private static RegistryObject<BaseReinforcedBlock> registerFullBlock(String name, IEBlocks.BlockEntry<? extends Block> block){
        RegistryObject<BaseReinforcedBlock> reinforcedBlock = SCBEBlocks.reinforcedBlock(name, block::get,SCBEBlocks.BLOCKS);
        blockLootData.add(SCBEBlockLootData.dropSelf(reinforcedBlock));
        creativeTabItems.add(reinforcedBlock::get);
        blockTagData.add(SCBEBlockTagData.mineWithPickaxe(reinforcedBlock::get));
        return reinforcedBlock;
    }
    private static RegistryObject<BaseReinforcedBlock> registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block,String parentModel,String renderType) {
        RegistryObject<BaseReinforcedBlock> reinforcedBlock = registerFullBlock(name, block);
        addSimpleModel(name,reinforcedBlock,parentModel,block.getId(),renderType);
        return reinforcedBlock;
    }
    private static RegistryObject<BaseReinforcedBlock> registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block,String parentModel) {
        return registerFullSimpleBlock(name, block, parentModel, null);
    }
    private static RegistryObject<BaseReinforcedBlock> registerFullVariantsBlock(String name, IEBlocks.BlockEntry<? extends Block> block, String parentModel, Map<String, ResourceLocation> textures,int variantCount){
        RegistryObject<BaseReinforcedBlock> reinforcedBlock = registerFullBlock(name, block);
        addVariantsModel(name,reinforcedBlock,parentModel,textures,variantCount);
        return reinforcedBlock;
    }
    private static RegistryObject<BaseReinforcedBlock> registerFullVariantsBlock(String name, IEBlocks.BlockEntry<? extends Block> block, Map<String, ResourceLocation> textures,int variantCount) {
        return registerFullVariantsBlock(name, block, "block/reinforced_cube_all", textures, variantCount);
    }
    private static RegistryObject<BaseReinforcedBlock> registerFullSimpleBlock(String name, IEBlocks.BlockEntry<? extends Block> block) {
        return registerFullSimpleBlock(name, block, "block/reinforced_cube_all");
    }
}
