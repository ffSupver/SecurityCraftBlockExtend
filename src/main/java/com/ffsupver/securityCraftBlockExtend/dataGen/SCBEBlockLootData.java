package com.ffsupver.securityCraftBlockExtend.dataGen;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.function.Supplier;

public class SCBEBlockLootData{
        private final Supplier<? extends Block> block;
        private final BlockLootType type;
        private final Set<ItemLike> items;

    public SCBEBlockLootData(Supplier<? extends Block> block, BlockLootType type, Set<ItemLike> items) {
        this.block = block;
        this.type = type;
        this.items = items;
    }
    public SCBEBlockLootData(Supplier<? extends Block> block, BlockLootType type) {
        this(block,type,null);
    }

    public Supplier<? extends Block> block() {
        return block;
    }

    public BlockLootType type() {
        return type;
    }
    public Set<ItemLike> items() {
        return items;
    }

    public enum BlockLootType {
        /** 掉落自身 */
        DROP_SELF,
        /** 无掉落 */
        NO_DROP,
        /** 台阶掉落 根据BlockState */
        SLAB,
        VERTICAL_SLAB,
        CREATEDECO_CATWALK_RAILING,
        CREATEDECO_CATWALK_STAIRS,
        /** 指定物品掉落 */
        SPECIAL
    }
    public static SCBEBlockLootData dropSelf(Supplier<? extends Block> block){
        return new SCBEBlockLootData(block, BlockLootType.DROP_SELF);
    }
}