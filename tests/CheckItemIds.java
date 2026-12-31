package goetyrelics;

import java.util.HashSet;

public class CheckItemIds {
    public static void main(String[] args) {
        assert ItemIds.PATHS.size() == 32;
        assert new HashSet<>(ItemIds.PATHS.values()).size() == 32;
        ItemIds.PATHS.forEach((key, path) -> {
            assert !ItemIds.PATHS.containsKey(path);
            assert ItemIds.key(path).equals(key);
            String legacy = "goetyrelics:" + key;
            String current = "goetyrelics:" + path;
            assert ItemIds.itemId(legacy).equals(current);
            assert ItemIds.fusionId(current).equals(legacy);
            for (String part : FusionRules.parts(key)) {
                String resolved = ItemIds.itemId(part);
                assert FusionRules.conflicts(ItemIds.fusionId(current)).contains(ItemIds.fusionId(resolved));
                assert FusionRules.conflicts(ItemIds.fusionId(resolved)).contains(legacy);
            }
        });
        assert ItemIds.itemId("goety:claw").equals("goety:claw");
        assert ItemIds.fusionId("other:astral_mantle").equals("other:astral_mantle");
    }
}
