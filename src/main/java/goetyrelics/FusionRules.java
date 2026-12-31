package goetyrelics;

import java.util.*;

/** Item IDs only. Optional add-ons need not be present to build the indexes. */
final class FusionRules {
    private static final String PREFIX = "goetyrelics:";
    // Direct components in tooltip order. Nested components also inherit rarity.
    private static final Map<String, List<String>> PARTS = Map.ofEntries(
        Map.entry("astral_crown", List.of("goety:frost_crown", "goety:wind_crown", "goety:storm_crown",
            "goety:wild_crown", "goety:nether_crown", "goety:abyss_crown", "goety:void_crown",
            "goety:nameless_crown", "goety:unholy_hat", "goety:amethyst_necklace")),
        Map.entry("astral_robe", List.of("goety:frost_robe", "goety:wind_robe", "goety:storm_robe",
            "goety:wild_robe", "goety:nether_robe", "goety:abyss_robe", "goety:void_robe",
            "goety:nameless_cape", "goety:unholy_robe", "goety:geo_robe")),
        Map.entry("veil", List.of("goetyawaken:assassin_glove", "goetyawaken:dauntless_gloves")),
        Map.entry("bell", List.of("goety:grave_glove", "goety:thrash_glove")),
        Map.entry("ghost_ring", List.of()),
        Map.entry("claw", List.of("goetyrelics:ghost_ring")),
        Map.entry("grasp", List.of("goetyrelics:claw", "goetyrelics:bell")),
        Map.entry("eclipse", List.of("goetyrelics:veil", "goetyrelics:grasp")),
        Map.entry("fault", List.of("goety:amethyst_necklace", "goety:ring_of_force")),
        Map.entry("caldera", List.of("goetyrelics:fault", "goetyawaken:fang_art")),
        Map.entry("muster", List.of("goety:ring_of_the_forge", "goety:ring_of_thirst")),
        Map.entry("legion", List.of("goetyrelics:muster")),
        Map.entry("barrage", List.of("goetyawaken:gatling_charm", "goetyawaken:detonation_ring")),
        Map.entry("watch", List.of("goety:alarming_charm", "goety:feline_amulet")),
        Map.entry("skip", List.of("goetyawaken:ripplewalk", "goetyawaken:jelly_ribbon")),
        Map.entry("mirror", List.of("goety:targeting_monocle", "goety:illusion_robe")),
        Map.entry("codex", List.of("goety:focus_pack")),
        Map.entry("mandate", List.of("goetyrelics:drum", "goetyrelics:legion")),
        Map.entry("avarice", List.of("goety:ring_of_want", "goety:ring_of_thirst", "goety:ring_of_wrecking")),
        Map.entry("supper", List.of("goety:pendant_of_hunger")),
        Map.entry("requiem", List.of("goeticlegacy:knot_scrow", "goeticlegacy:nameless_scrow", "goeticlegacy:briar_scrow")),
        Map.entry("balance", List.of("goeticlegacy:confluent_jade", "goeticlegacy:jade_amulet", "goetyrelics:prism")),
        Map.entry("bane", List.of("goety_ladder:clear_charm", "goety_ladder:ill_charm", "goety_ladder:ill_of_ills")),
        Map.entry("prison", List.of("goety_revelation:ice_charm", "goety:frost_crown", "goetyrelics:ember")),
        Map.entry("wings", List.of("goety_revelation:gold_feather", "goety:star_amulet"))
    );

    // Only these fusions stand in for their components in Goety's hasCurio checks.
    // Effects implemented by the fusion itself must not run a second time.
    private static final Set<String> PROXIES = Set.of(
        "astral_crown", "astral_robe", "veil", "bell", "grasp", "eclipse", "fault", "caldera", "muster", "legion", "mandate", "barrage",
        "watch", "skip", "mirror", "avarice", "bane", "prison", "wings");
    private static final Map<String, Set<String>> CONFLICTS = new HashMap<>();
    private static final Map<String, Set<String>> PROVIDERS = new HashMap<>();

    static {
        for (String key : PARTS.keySet()) {
            String item = PREFIX + key;
            exclude(item, item);
            Set<String> components = new HashSet<>();
            collect(key, components);
            for (String part : components) {
                exclude(item, part);
                if (PROXIES.contains(key) && !part.startsWith(PREFIX) && !part.equals("goety:ring_of_wrecking"))
                    PROVIDERS.computeIfAbsent(part, ignored -> new HashSet<>()).add(key);
            }
        }
        exclude(PREFIX + "astral_crown", "goety:unholy_hat_halo");
        exclude(PREFIX + "astral_crown", "goety:necro_crown");
        exclude(PREFIX + "astral_robe", "goety:necro_cape");
        exclude(PREFIX + "astral_robe", "goety:frost_robe_cryo");
        exclude(PREFIX + "astral_robe", "goety:nether_robe_warped");
        // Additional exclusions are not sources of tooltip text or powers.
        exclude(PREFIX + "mirror", "goety:illusion_robe_mirror");
        exclude(PREFIX + "codex", "goety:focus_bag");
        exclude(PREFIX + "avarice", PREFIX + "muster");
        exclude(PREFIX + "avarice", PREFIX + "legion");
        exclude(PREFIX + "avarice", PREFIX + "mandate");
    }

    private static void collect(String key, Set<String> result) {
        for (String part : parts(key))
            if (result.add(part) && part.startsWith(PREFIX))
                collect(part.substring(PREFIX.length()), result);
    }

    private static void exclude(String a, String b) {
        CONFLICTS.computeIfAbsent(a, ignored -> new HashSet<>()).add(b);
        CONFLICTS.computeIfAbsent(b, ignored -> new HashSet<>()).add(a);
    }

    static List<String> parts(String key) { return PARTS.getOrDefault(key, List.of()); }
    static Set<String> conflicts(String id) { return CONFLICTS.getOrDefault(id, Set.of()); }
    static Set<String> providers(String id) { return PROVIDERS.getOrDefault(id, Set.of()); }
    static Set<String> disabledWithFusions(Set<String> disabled) {
        if (disabled.isEmpty()) return Set.of();
        Set<String> result = new HashSet<>(disabled);
        for (String key : PARTS.keySet()) {
            Set<String> parts = new HashSet<>();
            collect(key, parts);
            for (String off : disabled) {
                if (parts.contains(PREFIX + off)) result.add(key);
            }
        }
        return Set.copyOf(result);
    }

    private FusionRules() {}
}
