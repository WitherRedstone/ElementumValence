package com.chinaex123.elementum_valence.common.block;

import net.minecraft.util.StringRepresentable;

public enum FertilizerType implements StringRepresentable {
    NONE("none", 1.0F, 1.0F, false),
    /** 氮肥：生长速度 +100% */
    NITROGEN("nitrogen", 2.0F, 1.0F, false),
    /** 磷肥：产量 +100% */
    PHOSPHORUS("phosphorus", 1.0F, 2.0F, false),
    /** 钾肥：免疫踩踏 */
    POTASSIUM("potassium", 1.0F, 1.0F, true),
    /** 复合肥：生长速度 +60%，产量 +60%，免疫踩踏 */
    COMPOUND("compound", 1.6F, 1.6F, true);

    private final String name;
    private final float growthMultiplier;
    private final float harvestMultiplier;
    private final boolean preventsTrample;

    FertilizerType(String name, float growthMultiplier, float harvestMultiplier, boolean preventsTrample) {
        this.name = name;
        this.growthMultiplier = growthMultiplier;
        this.harvestMultiplier = harvestMultiplier;
        this.preventsTrample = preventsTrample;
    }

    public float getGrowthMultiplier() {
        return this.growthMultiplier;
    }

    public float getHarvestMultiplier() {
        return this.harvestMultiplier;
    }

    public boolean preventsTrample() {
        return this.preventsTrample;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
