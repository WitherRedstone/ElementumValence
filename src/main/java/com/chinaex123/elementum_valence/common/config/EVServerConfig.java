package com.chinaex123.elementum_valence.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.LinkedHashMap;
import java.util.Map;

public class EVServerConfig {

    public static final ModConfigSpec SPEC;

    // ===== 机器 =====
    public static final ModConfigSpec.IntValue ALLOY_FORGE_ENERGY_CAPACITY;
    public static final ModConfigSpec.IntValue ALLOY_FORGE_FLUID_CAPACITY;
    public static final ModConfigSpec.IntValue ENERGY_CELL_CAPACITY;
    public static final ModConfigSpec.IntValue ENERGY_CELL_TRANSFER_RATE;
    public static final ModConfigSpec.IntValue FLUID_TANK_CAPACITY;
    public static final ModConfigSpec.IntValue GAS_TANK_CAPACITY;
    public static final ModConfigSpec.IntValue SOLAR_PANEL_CAPACITY;
    public static final ModConfigSpec.IntValue SOLAR_PANEL_MAX_GENERATION;
    public static final ModConfigSpec.IntValue SOLAR_PANEL_MIN_GENERATION;
    public static final ModConfigSpec.IntValue SOLAR_PANEL_CHARGE_RATE;
    public static final ModConfigSpec.IntValue LARGE_SOLAR_PANEL_CAPACITY;
    public static final ModConfigSpec.IntValue LARGE_SOLAR_PANEL_MAX_GENERATION;
    public static final ModConfigSpec.IntValue LARGE_SOLAR_PANEL_MIN_GENERATION;
    public static final ModConfigSpec.IntValue LARGE_SOLAR_PANEL_CHARGE_RATE;
    public static final ModConfigSpec.IntValue HYDRO_GENERATOR_CAPACITY;
    public static final ModConfigSpec.IntValue HYDRO_GENERATOR_FLUID_CAPACITY;
    public static final ModConfigSpec.IntValue HYDRO_GENERATOR_CHARGE_RATE;

    // ===== 管道 =====
    private static final String[] PIPE_MATERIALS = {"steel", "stainless_steel", "titanium_grade", "neodymium"};
    private static final String[] PIPE_TYPES = {"energy_pipe", "item_pipe", "fluid_pipe", "gas_pipe"};
    private static final Map<String, ModConfigSpec.IntValue> PIPE_CAPACITY = new LinkedHashMap<>();
    private static final Map<String, ModConfigSpec.IntValue> PIPE_TRANSFER = new LinkedHashMap<>();

    // ===== 电池 =====
    private static final String[] BATTERY_IDS = {
            "lithium_ion_battery", "tritium_battery", "radioisotope_battery",
            "fluoride_ion_battery", "quantum_battery"
    };
    private static final Map<String, ModConfigSpec.LongValue> BATTERY_CAPACITY = new LinkedHashMap<>();
    private static final Map<String, ModConfigSpec.LongValue> BATTERY_RECHARGE = new LinkedHashMap<>();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("机器配置").push("Machines");

        builder.comment("物质合金炉").push("Material Alloy Forge");
        ALLOY_FORGE_ENERGY_CAPACITY = builder
                .comment("内部 FE 上限")
                .comment("Internal FE capacity")
                .defineInRange("energy_capacity", 1_2000, 0, Integer.MAX_VALUE);
        ALLOY_FORGE_FLUID_CAPACITY = builder
                .comment("内部流体罐容量")
                .comment("Internal fluid tank capacity")
                .defineInRange("fluid_capacity", 4000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("储能舱").push("Energy Cell");
        ENERGY_CELL_CAPACITY = builder
                .comment("FE 容量上限")
                .comment("Max FE capacity")
                .defineInRange("capacity", 64_0000, 0, Integer.MAX_VALUE);
        ENERGY_CELL_TRANSFER_RATE = builder
                .comment("每次给物品充/放电的 FE 上限（每 tick）")
                .comment("Max FE per item charge/discharge (per tick)")
                .defineInRange("transfer_rate", 1_0000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("储液罐").push("Fluid Tank");
        FLUID_TANK_CAPACITY = builder
                .comment("流体容量")
                .comment("Fluid capacity")
                .defineInRange("capacity", 6_4000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("储气罐").push("Gas Tank");
        GAS_TANK_CAPACITY = builder
                .comment("气体容量")
                .comment("Gas capacity")
                .defineInRange("capacity", 6_4000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("太阳能电池板").push("Solar Panel");
        SOLAR_PANEL_CAPACITY = builder
                .comment("内部 FE 上限")
                .comment("Internal FE capacity")
                .defineInRange("energy_capacity", 48_0000, 0, Integer.MAX_VALUE);
        SOLAR_PANEL_MAX_GENERATION = builder
                .comment("正午最大发电量（FE/t）")
                .comment("Max FE generated per tick at noon")
                .defineInRange("max_generation", 480, 0, Integer.MAX_VALUE);
        SOLAR_PANEL_MIN_GENERATION = builder
                .comment("最小发电量（FE/t）")
                .comment("Min FE generated per tick")
                .defineInRange("min_generation", 24, 0, Integer.MAX_VALUE);
        SOLAR_PANEL_CHARGE_RATE = builder
                .comment("每 tick 给物品充电的 FE 上限")
                .comment("Max FE per tick charged into the slot item")
                .defineInRange("charge_rate", 1_0000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("大型太阳能电池板").push("Large Solar Panel");
        LARGE_SOLAR_PANEL_CAPACITY = builder
                .comment("内部 FE 上限")
                .comment("Internal FE capacity")
                .defineInRange("energy_capacity", 128_0000, 0, Integer.MAX_VALUE);
        LARGE_SOLAR_PANEL_MAX_GENERATION = builder
                .comment("正午最大发电量（FE/t）")
                .comment("Max FE generated per tick at noon")
                .defineInRange("max_generation", 6400, 0, Integer.MAX_VALUE);
        LARGE_SOLAR_PANEL_MIN_GENERATION = builder
                .comment("最小发电量（FE/t）")
                .comment("Min FE generated per tick")
                .defineInRange("min_generation", 1280, 0, Integer.MAX_VALUE);
        LARGE_SOLAR_PANEL_CHARGE_RATE = builder
                .comment("每 tick 给物品充电的 FE 上限")
                .comment("Max FE per tick charged into the slot item")
                .defineInRange("charge_rate", 1_0000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.comment("水力发电机").push("Hydro Generator");
        HYDRO_GENERATOR_CAPACITY = builder
                .comment("内部 FE 上限")
                .comment("Internal FE capacity")
                .defineInRange("energy_capacity", 2_4000, 0, Integer.MAX_VALUE);
        HYDRO_GENERATOR_FLUID_CAPACITY = builder
                .comment("内部流体罐容量")
                .comment("Internal fluid tank capacity")
                .defineInRange("fluid_capacity", 4000, 0, Integer.MAX_VALUE);
        HYDRO_GENERATOR_CHARGE_RATE = builder
                .comment("每 tick 给物品充电的 FE 上限")
                .comment("Max FE per tick charged into the slot item")
                .defineInRange("charge_rate", 1_0000, 0, Integer.MAX_VALUE);
        builder.pop();

        builder.pop();

        builder.comment("管道配置").push("Pipes");
        int[][] energyDefaults = {{1_2800, 6400}, {25_6000, 12_8000}, {51_2000, 25_6000}, {409_6000, 204_8000}};
        int[][] itemDefaults = {{4, 2}, {64, 32}, {128, 64}, {256, 128}};
        int[][] fluidDefaults = {{3200, 1600}, {12_8000, 6_4000}, {51_2000, 25_6000}, {204_8000, 102_4000}};
        int[][] gasDefaults = {{3200, 1600}, {12_8000, 6_4000}, {51_2000, 25_6000}, {204_8000, 102_4000}};
        for (int i = 0; i < PIPE_MATERIALS.length; i++) {
            String material = PIPE_MATERIALS[i];
            builder.comment(material).push(material);
            for (String type : PIPE_TYPES) {
                int[] defaults = switch (type) {
                    case "energy_pipe" -> energyDefaults[i];
                    case "item_pipe" -> itemDefaults[i];
                    case "fluid_pipe" -> fluidDefaults[i];
                    default -> gasDefaults[i];
                };
                String key = material + "." + type;
                builder.comment(type).push(type);
                PIPE_CAPACITY.put(key, builder
                        .comment("内部容量（FE/mB/物品数）")
                        .comment("Internal capacity (FE / mB / items)")
                        .defineInRange("capacity", defaults[0], 0, 10_0000_0000));
                PIPE_TRANSFER.put(key, builder
                        .comment("每 tick 传输上限")
                        .comment("Max transfer per tick")
                        .defineInRange("transfer_rate", defaults[1], 0, 10_0000_0000));
                builder.pop();
            }
            builder.pop();
        }
        builder.pop();

        builder.comment("电池配置").push("Batteries");
        long[] batteryCapacities = {5_0000L, 50_0000L, 400_0000L, 5200_0000L, 2_4000_0000L};
        long[] batteryRecharges = {0L, 50L, 500L, 2400L, 6400L};
        for (int i = 0; i < BATTERY_IDS.length; i++) {
            builder.comment(BATTERY_IDS[i]).push(BATTERY_IDS[i]);
            BATTERY_CAPACITY.put(BATTERY_IDS[i], builder
                    .comment("FE 容量")
                    .comment("FE Capacity")
                    .defineInRange("capacity", batteryCapacities[i], 0L, Long.MAX_VALUE));
            BATTERY_RECHARGE.put(BATTERY_IDS[i], builder
                    .comment("每 tick 自恢复的 FE")
                    .comment("FE auto-regenerated per tick")
                    .defineInRange("recharge", batteryRecharges[i], 0L, Long.MAX_VALUE));
            builder.pop();
        }
        builder.pop();

        SPEC = builder.build();
    }

    public static int pipeCapacity(String material, String type) {
        return PIPE_CAPACITY.get(material + "." + type).get();
    }

    public static int pipeTransferRate(String material, String type) {
        return PIPE_TRANSFER.get(material + "." + type).get();
    }

    public static int safeGet(ModConfigSpec.IntValue value, int fallback) {
        try {
            return value.get();
        } catch (IllegalStateException notLoadedYet) {
            return fallback;
        }
    }

    public static long safeGet(ModConfigSpec.LongValue value, long fallback) {
        try {
            return value.get();
        } catch (IllegalStateException notLoadedYet) {
            return fallback;
        }
    }

    public static long batteryCapacity(String id) {
        return BATTERY_CAPACITY.get(id).get();
    }

    public static long batteryRecharge(String id) {
        return BATTERY_RECHARGE.get(id).get();
    }
}
