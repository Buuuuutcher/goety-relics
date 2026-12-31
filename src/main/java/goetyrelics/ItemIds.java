package goetyrelics;

import java.util.Map;
import java.util.stream.Collectors;

/** Stable config/ritual keys and their public Forge item paths. Never derive IDs at runtime. */
final class ItemIds {
    private static final String PREFIX = "goetyrelics:";
    static final Map<String, String> PATHS = Map.ofEntries(
        Map.entry("astral_crown", "astral_diadem"),
        Map.entry("astral_robe", "astral_mantle"),
        Map.entry("avarice", "ring_of_avarice"),
        Map.entry("balance", "scales_of_yin_and_yang"),
        Map.entry("bane", "all_banes_as_one"),
        Map.entry("barrage", "burst_arrow_charm"),
        Map.entry("bell", "scythe_and_hammer_gauntlet"),
        Map.entry("caldera", "fanged_crown_of_the_rift"),
        Map.entry("claw", "soulstealers_claw"),
        Map.entry("codex", "codex_of_myriad_spells"),
        Map.entry("drum", "war_drum_of_the_legion"),
        Map.entry("eclipse", "eclipse_gauntlet_of_many_arts"),
        Map.entry("ember", "frostfire_ember"),
        Map.entry("fault", "faultline_pendant"),
        Map.entry("flute", "soulcallers_bone_flute"),
        Map.entry("ghost_ring", "phantom_ring"),
        Map.entry("grasp", "grasp_of_the_netherworld"),
        Map.entry("heart", "heart_of_gluttony"),
        Map.entry("legion", "standard_of_no_return"),
        Map.entry("mandate", "underworld_mandate_lord_of_legions"),
        Map.entry("mirror", "illusionists_monocle"),
        Map.entry("muster", "signet_of_command"),
        Map.entry("pact", "sacrificial_totem"),
        Map.entry("prism", "prism_of_all_magic"),
        Map.entry("prison", "prison_of_eternal_frost"),
        Map.entry("reins", "reins_of_the_spirit_rider"),
        Map.entry("requiem", "scripture_of_death"),
        Map.entry("skip", "wave_walking_silk_slippers"),
        Map.entry("supper", "carrion_pendant"),
        Map.entry("veil", "shadowstrike_gloves"),
        Map.entry("watch", "cats_eye_watch_bell"),
        Map.entry("wings", "windborne_plumes")
    );
    private static final Map<String, String> KEYS = PATHS.entrySet().stream()
        .collect(Collectors.toUnmodifiableMap(Map.Entry::getValue, Map.Entry::getKey));

    static String path(String key) {
        String path = PATHS.get(key);
        if (path == null) throw new IllegalArgumentException("Unknown relic: " + key);
        return path;
    }

    static String key(String path) {
        return KEYS.getOrDefault(path, path);
    }

    static String itemId(String internal) {
        return internal.startsWith(PREFIX) ? PREFIX + path(internal.substring(PREFIX.length())) : internal;
    }

    static String fusionId(String registered) {
        return registered.startsWith(PREFIX) ? PREFIX + key(registered.substring(PREFIX.length())) : registered;
    }

    private ItemIds() {}
}
