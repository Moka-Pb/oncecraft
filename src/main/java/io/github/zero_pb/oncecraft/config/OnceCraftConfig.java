package io.github.zero_pb.oncecraft.config;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Decides which items are "craft only once" targets.
 *
 * <p>An item is restricted when all of these hold:
 * <ol>
 *   <li>it does not match any {@code excludePatterns} entry (glob patterns
 *       over the full {@code modid:path} id, {@code *} matches anything), and</li>
 *   <li>either its id is listed in one of the target lists
 *       ({@code ae2Machines} / {@code mekanismMachines} / {@code extraItems}),
 *       or its mod id is listed in {@code targetMods} and (when
 *       {@code onlyBlocks} is on) it is a block item.</li>
 * </ol>
 *
 * <p>Defaults: an explicit per-item list naming the Mekanism / AE2
 * machines a base normally needs only one of. Machines that are normally
 * built several times (AE2 inscribers, chargers and growth accelerators,
 * crafting storages, decorative blocks, Mekanism factories, tanks and
 * multiblock parts) are deliberately not listed, and {@code targetMods}
 * is empty, so they stay freely craftable. Cables and Mekanism
 * transmitters remain excluded via {@code excludePatterns} even when a
 * mod id is added to {@code targetMods}.
 *
 * <p>The spec is split into {@code [general]} and {@code [targets]}
 * categories with generous comments so the generated
 * {@code oncecraft-common.toml} stays easy to read and edit by hand.
 */
public final class OnceCraftConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue BLOCK_AUTO_CRAFT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_ITEMS_AE2;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_ITEMS_MEKANISM;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_ITEMS_EXTRA;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_MODS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDE_PATTERNS;
    public static final ForgeConfigSpec.BooleanValue ONLY_BLOCKS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        // ------------------------------------------------------------------
        // General switches
        // ------------------------------------------------------------------
        builder.comment(
                "==================================================================",
                " OnceCraft",
                "",
                " Machines on the target lists can be crafted only ONCE",
                " (per player by hand, once per world for autocrafting).",
                "",
                " To change a target, add or remove its line in the lists",
                " under [targets]. Item ids look like:",
                "     \"appliedenergistics2:inscriber\"",
                "==================================================================");
        builder.push("general");

        ENABLED = builder
                .comment("Master switch.",
                        "true  = the restrictions below are active.",
                        "false = nothing is restricted, as if the mod was not installed.")
                .define("enabled", true);

        BLOCK_AUTO_CRAFT = builder
                .comment("Also restrict autocrafting?",
                        "",
                        "When true, once an item has been crafted (by hand or by",
                        "machine), AE2 pattern providers refuse to push patterns",
                        "that would produce it again, recipe-based crafters such as",
                        "the AE2 molecular assembler produce nothing for it, and an",
                        "item that was made by autocrafting also blocks later",
                        "hand crafting.")
                .define("blockAutoCraft", true);

        builder.pop();

        // ------------------------------------------------------------------
        // Targets
        // ------------------------------------------------------------------
        builder.comment(
                "==================================================================",
                " Targets — which machines are craft-once",
                "",
                " One item id per line. Add a line to restrict a machine,",
                " delete a line to allow it again. The three lists are simply",
                " added together; they are split by mod only to keep this",
                " file easy to read.",
                "==================================================================");
        builder.push("targets");

        TARGET_ITEMS_AE2 = builder
                .comment("----------------------------------------------------------",
                        " Applied Energistics 2 — one per network is enough.",
                        "",
                        " NOT listed on purpose (build as many as you like):",
                        " inscriber, charger, growth accelerator, crafting",
                        " storages / accelerators, spatial pylons, decorative",
                        " blocks, all cables and all cable parts (terminals,",
                        " buses, planes, ...).",
                        "----------------------------------------------------------")
                .defineList("ae2Machines",
                        List.of(
                                "appliedenergistics2:controller",
                                "appliedenergistics2:drive",
                                "appliedenergistics2:chest",
                                "appliedenergistics2:interface",
                                "appliedenergistics2:pattern_provider",
                                "appliedenergistics2:molecular_assembler",
                                "appliedenergistics2:energy_acceptor",
                                "appliedenergistics2:vibration_chamber",
                                "appliedenergistics2:crystal_resonance_generator",
                                "appliedenergistics2:matter_condenser",
                                "appliedenergistics2:security_station",
                                "appliedenergistics2:io_port",
                                "appliedenergistics2:storage_monitor",
                                "appliedenergistics2:cell_workbench",
                                "appliedenergistics2:spatial_io_port",
                                "appliedenergistics2:spatial_anchor",
                                "appliedenergistics2:quantum_ring",
                                "appliedenergistics2:quantum_link_chamber",
                                "appliedenergistics2:crafting_unit",
                                "appliedenergistics2:crafting_monitor",
                                "appliedenergistics2:energy_cell",
                                "appliedenergistics2:dense_energy_cell"),
                        o -> o instanceof String);

        TARGET_ITEMS_MEKANISM = builder
                .comment("----------------------------------------------------------",
                        " Mekanism — single-purpose processing machines.",
                        "",
                        " NOT listed on purpose (build as many as you like):",
                        " factories, energy cubes, fluid / chemical tanks,",
                        " multiblock parts (fission reactor, turbine, boiler,",
                        " matrix, SPS, ...), bins, and all transmitters",
                        " (pipes / tubes / transporters / conductors / cables).",
                        "----------------------------------------------------------")
                .defineList("mekanismMachines",
                        List.of(
                                "mekanism:metallurgic_infuser",
                                "mekanism:enrichment_chamber",
                                "mekanism:crusher",
                                "mekanism:osmium_compressor",
                                "mekanism:combiner",
                                "mekanism:purification_chamber",
                                "mekanism:chemical_injection_chamber",
                                "mekanism:electrolytic_separator",
                                "mekanism:chemical_oxidizer",
                                "mekanism:chemical_infuser",
                                "mekanism:chemical_dissolution_chamber",
                                "mekanism:chemical_washer",
                                "mekanism:chemical_crystallizer",
                                "mekanism:solar_neutron_activator",
                                "mekanism:isotopic_centrifuge",
                                "mekanism:nutritional_liquifier",
                                "mekanism:antiprotonic_nucleosynthesizer",
                                "mekanism:teleporter",
                                "mekanism:digital_miner",
                                "mekanism:formulaic_assemblicator",
                                "mekanism:quantum_entangloporter",
                                "mekanism:dimensional_stabilizer"),
                        o -> o instanceof String);

        TARGET_ITEMS_EXTRA = builder
                .comment("----------------------------------------------------------",
                        " Your own additions — any mod, block or not.",
                        "",
                        " Example:",
                        "     \"somemod:some_machine\",",
                        "----------------------------------------------------------")
                .defineList("extraItems", List.of(), o -> o instanceof String);

        TARGET_MODS = builder
                .comment("----------------------------------------------------------",
                        " Whole-mod targets (advanced).",
                        "",
                        " Mod ids written here have ALL their items restricted",
                        " (subject to onlyBlocks and excludePatterns below).",
                        " Empty by default — the per-item lists above are the",
                        " normal way to choose targets.",
                        "----------------------------------------------------------")
                .defineList("targetMods",
                        List.of(),
                        o -> o instanceof String);

        EXCLUDE_PATTERNS = builder
                .comment("----------------------------------------------------------",
                        " Never restricted, even if listed above.",
                        "",
                        " Glob patterns over the full item id (\"modid:path\");",
                        " \"*\" matches any text. The defaults keep cables,",
                        " Mekanism transmitters (pipes / tubes / transporters /",
                        " conductors) and Mekanism bins craftable without",
                        " limit, since they are used in stacks.",
                        "----------------------------------------------------------")
                .defineList("excludePatterns",
                        List.of(
                                "*:*cable*",
                                "mekanism:*_mechanical_pipe",
                                "mekanism:*_pressurized_tube",
                                "mekanism:*_logistical_transporter",
                                "mekanism:*_thermodynamic_conductor",
                                "mekanism:*_universal_cable",
                                "mekanism:*_bin"),
                        o -> o instanceof String);

        ONLY_BLOCKS = builder
                .comment("When true, the targetMods rule above only covers block items",
                        "(placeable blocks), so materials and components from those",
                        "mods stay freely craftable.",
                        "Items on the target lists are restricted regardless of",
                        "this setting.")
                .define("onlyBlocks", true);

        builder.pop();

        SPEC = builder.build();
    }

    private OnceCraftConfig() {
    }

    /** True when the autocraft restrictions are active. */
    public static boolean autoCraftEnabled() {
        return ENABLED.get() && BLOCK_AUTO_CRAFT.get();
    }

    /** True when the given item may only be crafted once per player. */
    public static boolean isRestricted(Item item) {
        if (!ENABLED.get()) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id == null) {
            return false;
        }
        String full = id.toString();
        for (String pattern : EXCLUDE_PATTERNS.get()) {
            if (globMatches(pattern, full)) {
                return false;
            }
        }
        if (TARGET_ITEMS_AE2.get().contains(full)
                || TARGET_ITEMS_MEKANISM.get().contains(full)
                || TARGET_ITEMS_EXTRA.get().contains(full)) {
            return true;
        }
        if (TARGET_MODS.get().contains(id.getNamespace())) {
            return !ONLY_BLOCKS.get() || item instanceof BlockItem;
        }
        return false;
    }

    /** Glob match where {@code *} matches any (possibly empty) text. */
    static boolean globMatches(String pattern, String value) {
        StringBuilder regex = new StringBuilder("^");
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '*') {
                regex.append(".*");
            } else {
                regex.append(Pattern.quote(String.valueOf(c)));
            }
        }
        regex.append('$');
        return value.matches(regex.toString());
    }
}
