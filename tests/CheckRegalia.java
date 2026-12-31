package goetyrelics;

import java.util.HashSet;
import java.util.Set;

public class CheckRegalia {
 public static void main(String[] args) {
  for (String key : Set.of("astral_crown", "astral_robe")) {
   boolean crown = key.equals("astral_crown");
   Set<String> expected = new HashSet<>();
   for (String element : "frost wind storm nether wild abyss void".split(" "))
    expected.add("goety:" + element + (crown ? "_crown" : "_robe"));
   expected.add(crown ? "goety:amethyst_necklace" : "goety:geo_robe");
   expected.add(crown ? "goety:nameless_crown" : "goety:nameless_cape");
   expected.add(crown ? "goety:unholy_hat" : "goety:unholy_robe");
   assert !FusionRules.providers(crown ? "goety:necro_crown" : "goety:necro_cape").contains(key);
   var parts = FusionRules.parts(key);
   assert parts.size() == 10 && expected.equals(new HashSet<>(parts));
   for (String id : parts) {
    assert FusionRules.providers(id).contains(key);
    assert FusionRules.conflicts("goetyrelics:" + key).contains(id);
    assert FusionRules.conflicts(id).contains("goetyrelics:" + key);
   }
   assert FusionRules.disabledWithFusions(Set.of(key)).equals(Set.of(key));
   assert FusionRules.conflicts("goetyrelics:" + key).contains("goetyrelics:" + key);
   assert !FusionRules.conflicts("goetyrelics:" + key).contains(
       crown ? "goetyrelics:astral_robe" : "goetyrelics:astral_crown");
  }
  assert FusionRules.providers("goety:amethyst_necklace").containsAll(Set.of("fault","caldera","astral_crown"));
  assert FusionRules.providers("goety:frost_crown").containsAll(Set.of("prison","astral_crown"));
 }
}
