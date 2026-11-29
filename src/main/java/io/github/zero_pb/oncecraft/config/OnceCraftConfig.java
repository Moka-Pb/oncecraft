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
 *   <li>either its id is listed in {@code targetItems}, or its mod id is
 *       listed in {@code targetMods} and (when {@code onlyBlocks} is on) it
 *       is a block item.</li>
 * </ol>
 *
 * <p>Defaults (v0.2.2+): an explicit per-item list in {@code targetItems}
 * naming the Mekanism / AE2 machines a base normally needs only one of.
 * Machines that are normally built several times (AE2 inscribers,
 * chargers and growth accelerators, crafting storages, decorative
 * blocks, Mekanism factories, tanks and multiblock parts) are
 * deliberately not listed, and {@code targetMods} is empty, so they stay
 * freely craftable. Cables and Mekanism transmitters remain excluded via
 * {@code excludePatterns} even when a mod id is added to
 * {@code targetMods}.
 */
public final class OnceCraftConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue ONLY_BLOCKS;
    public static final ForgeConfigSpec.BooleanValue BLOCK_AUTO_CRAFT;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_MODS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> TARGET_ITEMS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDE_PATTERNS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        ENABLED = builder
                .comment("Master switch. When false, nothing is restricted.")
                .define("enabled", true);

        TARGET_MODS = builder
                .comment("Mod ids whose items are ALL restricted (subject to onlyBlocks and",
                        "excludePatterns). Empty by default: the default targets are the",
                        "per-item list in targetItems below, so machines that are normally",
                        "built several times (inscribers, factories, multiblock parts, ...)",
                        "stay craftable. Add a mod id here if you want the broad behaviour back.")
                .defineList("targetMods",
                        List.of(),
                        o -> o instanceof String);

        TARGET_ITEMS = builder
                .comment("Item ids that are always restricted, from any mod. These apply even",
                        "when onlyBlocks is on and the item is not a block item. Exclusions",
                        "still win. The defaults list the Mekanism / AE2 machines that a base",
                        "normally needs only one of; edit freely — one id per line.")
                .defineList("targetItems",
                        List.of(
                                // Applied Energistics 2 — one per network is enough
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
                                "appliedenergistics2:dense_energy_cell",
                                // Mekanism — single-purpose processing machines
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

        EXCLUDE_PATTERNS = builder
                .comment("Glob patterns over the full item id (\"modid:path\"); \"*\" matches any text.",
                        "Matching items are never restricted. Defaults keep cables, Mekanism",
                        "transmitters (pipes / tubes / transporters / conductors) and Mekanism bins",
                        "craftable without limit, since they are used in stacks.")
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
                .comment("When true, the targetMods rule only covers block items (placeable blocks),",
                        "so materials and components from those mods stay freely craftable.",
                        "Items listed in targetItems are restricted regardless of this setting.")
                .define("onlyBlocks", true);

        BLOCK_AUTO_CRAFT = builder
                .comment("When true, autocrafting is restricted as well: once an item has been",
                        "crafted (by hand or by machine), AE2 pattern providers refuse to push",
                        "patterns that would produce it again, recipe-based crafters such as",
                        "the AE2 molecular assembler produce nothing for it, and an item that",
                        "was made by autocrafting also blocks later hand crafting.")
                .define("blockAutoCraft", true);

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
        for (String target : TARGET_ITEMS.get()) {
            if (target.equals(full)) {
                return true;
            }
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
