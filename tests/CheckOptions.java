package goetyrelics;

import java.util.Set;

public class CheckOptions {
    public static void main(String[] args) {
        assert FusionRules.disabledWithFusions(Set.of()).isEmpty();
        assert FusionRules.disabledWithFusions(Set.of("muster")).equals(Set.of("muster","legion","mandate"));
        assert FusionRules.disabledWithFusions(Set.of("ghost_ring")).equals(Set.of("ghost_ring","claw","grasp","eclipse"));
        assert FusionRules.disabledWithFusions(Set.of("mandate")).equals(Set.of("mandate"));
        assert FusionRules.disabledWithFusions(Set.of("prism","ember")).equals(Set.of("prism","balance","ember","prison"));
    }
}
