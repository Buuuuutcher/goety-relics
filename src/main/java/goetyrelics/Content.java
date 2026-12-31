package goetyrelics;

import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.fml.ModList;

/** Only resource names cross the optional mod boundary. */
final class Content {
    private static final List<String> BASE = List.of(
        "ghost_ring", "claw", "grasp", "bell", "fault", "muster", "legion", "watch", "drum", "pact", "flute",
        "astral_crown", "astral_robe", "prism", "ember", "reins", "mandate","avarice","mirror","codex","supper");
    private static final List<String> AWAKEN = List.of(
        "veil", "eclipse", "caldera", "barrage", "skip");

    static boolean delight() {
        return ModList.get().isLoaded("goetydelight");
    }

    static List<String> enabled() {
        var entries = new ArrayList<>(BASE);
        if (ModList.get().isLoaded("goetyawaken")) entries.addAll(AWAKEN);
        if (delight()) entries.add("heart");
        if(ModList.get().isLoaded("goeticlegacy")) entries.addAll(List.of("requiem","balance"));
        if(ModList.get().isLoaded("goety_ladder")) entries.add("bane");
        if(ModList.get().isLoaded("goety_revelation")) entries.addAll(List.of("prison","wings"));
        return entries;
    }
    private Content() {}
}
