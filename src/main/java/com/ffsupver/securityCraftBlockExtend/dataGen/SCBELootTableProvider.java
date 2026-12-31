package com.ffsupver.securityCraftBlockExtend.dataGen;

import com.ffsupver.securityCraftBlockExtend.compat.Mods;
import com.ffsupver.securityCraftBlockExtend.registeries.SCBEBlocks;
import com.github.talrey.createdeco.blocks.CatwalkRailingBlock;
import com.github.talrey.createdeco.blocks.CatwalkStairBlock;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.registries.RegistryObject;
import org.violetmoon.quark.content.building.block.VerticalSlabBlock;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.ffsupver.securityCraftBlockExtend.compat.create.blocks.CreateDecoReinforcedBlocks.findRailingForStairs;

public class SCBELootTableProvider extends LootTableProvider {

    public SCBELootTableProvider(PackOutput output) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(
                        SCBEBlockLoot::new,
                        LootContextParamSets.BLOCK
                )
        ));
    }

    private static class SCBEBlockLoot extends BlockLootSubProvider {

        protected SCBEBlockLoot() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }

        @Override
        protected void generate() {
            dropSelf(SCBEBlocks.REINFORCED_WET_SPONGE.get());
            add(SCBEBlocks.REINFORCED_REINFORCED_DEEPSLATE.get(),noDrop());

            // 兼容模块方块
            for (SCBEBlockLootData data : Mods.collectBlockLootData()) {
                Block block = data.block().get();
                switch (data.type()) {
                    case DROP_SELF -> dropSelf(block);
                    case NO_DROP -> add(block, noDrop());
                    case SLAB -> add(block,createSlabItemTable(block));
                    case VERTICAL_SLAB -> add(block,createVerticalSlabItemTable(block));
                    case CREATEDECO_CATWALK_RAILING  -> add(block, createCatwalkRailingItemTable(block));
                    case CREATEDECO_CATWALK_STAIRS -> add(block, createCatwalkStairsItemTable(block));
                    case SPECIAL -> add(block,createSpecialItemTable(block,data));
                }
            }
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            Set<Block> blocks = new HashSet<>(Set.of(SCBEBlocks.REINFORCED_WET_SPONGE.get(), SCBEBlocks.REINFORCED_REINFORCED_DEEPSLATE.get()));
            List<SCBEBlockLootData> blockLootData = Mods.collectBlockLootData();

            // 原生方块
            SCBEBlocks.BLOCKS.getEntries().stream()
                    .map(RegistryObject::get)
                    .filter(block -> blockLootData.stream().anyMatch(data -> data.block().get() == block))
                    .forEach(blocks::add);

            // 兼容模块方块
            blockLootData.forEach(data -> blocks.add(data.block().get()));

            return blocks;
        }

        protected LootTable.Builder createVerticalSlabItemTable(Block pBlock) {
            return LootTable.lootTable().withPool(
                    LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F))
                            .add(this.applyExplosionDecay(pBlock, LootItem.lootTableItem(pBlock).apply(
                                    SetItemCountFunction.setCount(ConstantValue.exactly(2.0F))
                                            .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(pBlock).setProperties(
                                                    StatePropertiesPredicate.Builder.properties().hasProperty(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.DOUBLE)
                                            ))
                            )))
            );
        }
        protected LootTable.Builder createCatwalkRailingItemTable(Block pBlock) {
            LootPoolSingletonContainer.Builder<?> entry = LootItem.lootTableItem(pBlock)
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(0.0F)));

            for (Direction dir : BlockStateProperties.HORIZONTAL_FACING.getPossibleValues()) {
                entry.apply(
                        SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(pBlock)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(CatwalkRailingBlock.fromDirection(dir), true)))
                );
            }

            return LootTable.lootTable().withPool(
                    LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(entry)
            );
        }

        protected LootTable.Builder createCatwalkStairsItemTable(Block pBlock) {
            LootPool.Builder stairsPool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(LootItem.lootTableItem(pBlock)
                            .apply(SetItemCountFunction.setCount(ConstantValue.exactly(1.0F))));

            Block railingBlock = findRailingForStairs(pBlock);
            LootPoolSingletonContainer.Builder<?> railingEntry = LootItem.lootTableItem(railingBlock)
                    .apply(SetItemCountFunction.setCount(ConstantValue.exactly(0.0F)));

            for (BooleanProperty railProp : new BooleanProperty[]{
                    CatwalkStairBlock.RAILING_LEFT,
                    CatwalkStairBlock.RAILING_RIGHT}) {
                railingEntry.apply(
                        SetItemCountFunction.setCount(ConstantValue.exactly(1.0F), true)
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(pBlock)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(railProp, true)))
                );
            }

            LootPool.Builder railingPool = LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(railingEntry);

            return LootTable.lootTable()
                    .withPool(stairsPool)
                    .withPool(railingPool);
        }

        protected LootTable.Builder createSpecialItemTable(Block pBlock, SCBEBlockLootData data) {
            LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F));
            if (data.items() != null){
                data.items().forEach(item -> pool.add(this.applyExplosionDecay(item, LootItem.lootTableItem(item))));
            }else {
                pool.add(this.applyExplosionDecay(pBlock, LootItem.lootTableItem(pBlock)));
            }
            return LootTable.lootTable().withPool(pool);
        }
    }
}