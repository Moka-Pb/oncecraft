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
 * <p>Defaults: every Mekanism / Applied Energistics 2 block item, except
 * cables and Mekanism transmitters (pipes, tubes, transporters, conductors)
 * and Mekanism bins, which are normally crafted in stacks.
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
                .comment("Mod ids whose items are restricted (subject to onlyBlocks and excludePatterns).",
                        "Default: Mekanism and Applied Energistics 2.")
                .defineList("targetMods",
                        List.of("mekanism", "appliedenergistics2"),
                        o -> o instanceof String);

        TARGET_ITEMS = builder
                .comment("Extra item ids that are always restricted, from any mod,",
                        "e.g. \"somemod:some_machine\". These apply even when onlyBlocks is on",
                        "and the item is not a block item. Exclusions still win.")
                .defineList("targetItems", List.of(), o -> o instanceof String);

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
