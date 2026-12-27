package goetyrelics;

/** Rolls are per empty slot. A high native quality roll (e.g. luck) is never downgraded. */
final class Mustering {
    static final int SIGNET = 1, STANDARD = 2, WEAPON = 40, FRAMES = 2;
    static int diamond(int rank) { return rank == STANDARD ? 34 : 16; }
    static int armor(int rank, int original, int roll) {
        if (rank == 0) return original;
        int common = (100 - diamond(rank)) / 3;
        return Math.max(original, Math.min(4, 1 + roll / common));
    }
    static boolean offerWeapon(int rank, boolean empty, int roll) {
        return rank > 0 && empty && roll < WEAPON;
    }
    static boolean sacrifice(boolean fromFocus, boolean ritual, boolean named) {
        return fromFocus && !ritual && !named;
    }
    private Mustering() {}
}
