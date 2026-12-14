package com.chinaex123.elementum_valence.common.init;

import com.chinaex123.elementum_valence.ElementumValence;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public interface EVCommonTags {

    interface ItemTags {
        // ==================== 模组本体 ====================
        /** 肥料 */
        TagKey<Item> FERTILIZERS = modItemTags("fertilizers");
        /** 模板 */
        TagKey<Item> MOLDS = modItemTags("molds");
        /** 电路板 */
        TagKey<Item> PCBS = modItemTags("pcbs");
        /** 高级电路板 */
        TagKey<Item> ADVANCED_PCBS = modItemTags("advanced_pcbs");
        /** 模块 */
        TagKey<Item> MODULE = modItemTags("module");
        /** 电池 */
        TagKey<Item> BATTERY = modItemTags("battery");

        // ==================== neoforge ====================

        private static TagKey<Item> modItemTags(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ElementumValence.MODID, name));
        }

        private static TagKey<Item> neoforgeItemTags(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", name));
        }

    }

    interface BlockTags {
        // ==================== 模组本体 ====================

        // ==================== neoforge ====================

        // ==================== 原版 ====================
        /** 原版耕地 */
        TagKey<Block> SUPPORTS_CROPS = mcBlockTags("supports_crops");

        private static TagKey<Block> modBlockTags(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ElementumValence.MODID, name));
        }

        private static TagKey<Block> neoforgeTags(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", name));
        }

        private static TagKey<Block> mcBlockTags(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("minecraft", name));
        }
    }
}
