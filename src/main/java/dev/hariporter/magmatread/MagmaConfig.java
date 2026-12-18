package dev.hariporter.magmatread;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class MagmaConfig {
    public static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue SNEAKING_PROTECTS;
    private static final ModConfigSpec.BooleanValue FROST_WALKER_PROTECTS;
    private static final ModConfigSpec.BooleanValue DAMAGE_NON_LIVING;
    private static final ModConfigSpec.BooleanValue SETS_FIRE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SNEAKING_PROTECTS = b.comment("If true, sneaking protects living entities on vanilla magma, like in vanilla.")
            .define("sneaking_protects_from_magma", false);
        FROST_WALKER_PROTECTS = b.comment("If true, Frost Walker protects from stepping on magma.")
            .define("frost_walker_protects_from_magma", true);
        DAMAGE_NON_LIVING = b.comment("If true, vanilla magma attempts one point of hot-floor damage on non-living entities.")
            .define("magma_damages_non_living_entities", false);
        SETS_FIRE = b.comment("If true, affected entities ignite for one second. Non-living entities need the damage setting enabled too.")
            .define("magma_sets_fire_to_entities", false);
        SPEC = b.build();
    }
    private MagmaConfig() {}

    private static boolean read(ModConfigSpec.BooleanValue v) {
        return SPEC.isLoaded() ? v.getAsBoolean() : v.getDefault();
    }

    public static boolean sneakingProtects() { return read(SNEAKING_PROTECTS); }
    public static boolean frostWalkerProtects() { return read(FROST_WALKER_PROTECTS); }
    public static boolean damageNonLiving() { return read(DAMAGE_NON_LIVING); }
    public static boolean setsFire() { return read(SETS_FIRE); }
}
