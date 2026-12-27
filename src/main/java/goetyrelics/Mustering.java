package goetyrelics;

/** Each issue uses only the highest equipped rank. */
final class Mustering {
    static final int SIGNET = 1, STANDARD = 2, MANDATE = 3, FRAMES = 2;
    static final int SCALE = 1_000_000;
    static int diamond(int rank) {
        return switch (rank) { case SIGNET -> 16; case STANDARD -> 28; case MANDATE -> 40; default -> 0; };
    }
    static int weapon(int rank) {
        return switch (rank) { case SIGNET -> 20; case STANDARD -> 35; case MANDATE -> 50; default -> 0; };
    }

    // Goety 2.5.62.2 starts at 0 or 1 and makes three independent luck rolls.
    // Keep natural diamonds. Only top up non-diamond slots to the target total.
    static int upgradeThreshold(int rank, boolean hasOwner, double luck) {
        float step = hasOwner ? 0.095F + (float)luck * 0.05F : 0.095F;
        double p = Math.ceil(Math.max(0F, Math.min(0.5F, step)) * (1 << 24)) / (1 << 24);
        double natural = 0.5 * p * p * p;
        return Math.max(0, (int)((diamond(rank) * (SCALE / 100) - SCALE * natural) / (1 - natural)));
    }
    static int armor(int original, int threshold, int roll) {
        if (roll < threshold) return 4;
        // Split the remainder between gold, chain and iron. Avoid integer rounding into diamond.
        return Math.max(original, 1 + (roll - threshold) * 3 / (SCALE - threshold));
    }
    static boolean offerWeapon(int rank, boolean empty, int roll) {
        return empty && roll < weapon(rank);
    }
    enum Bonus { NONE, SINGLE, LEVEL_TWO, PAIR }
    static Bonus bonus(int rank, int roll) {
        if (rank < STANDARD || roll >= 60) return Bonus.NONE;
        if (roll < 30) return Bonus.SINGLE;
        if (rank != MANDATE) return Bonus.NONE;
        return roll < 45 ? Bonus.LEVEL_TWO : Bonus.PAIR;
    }
    static boolean sacrifice(boolean fromFocus, boolean ritual, boolean named) {
        return fromFocus && !ritual && !named;
    }
    private Mustering() {}
}
