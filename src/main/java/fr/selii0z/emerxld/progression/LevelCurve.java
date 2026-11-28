package fr.selii0z.emerxld.progression;

/** Stable cumulative level thresholds; balance action XP rather than invalidating saved profiles. */
public final class LevelCurve {
    public static final int MAX_LEVEL = 200;
    private static final long[] THRESHOLDS = new long[MAX_LEVEL + 1];
    static {
        for (int level = 1; level < MAX_LEVEL; level++) {
            THRESHOLDS[level + 1] = THRESHOLDS[level] + 100L + 10L * level + (long) level * level;
        }
    }
    private LevelCurve() {}
    public static long threshold(int level) {
        if (level < 1 || level > MAX_LEVEL) throw new IllegalArgumentException("level");
        return THRESHOLDS[level];
    }
    public static long maxXp() { return threshold(MAX_LEVEL); }
    public static int level(long xp) {
        int low = 1, high = MAX_LEVEL;
        while (low < high) {
            int mid = (low + high + 1) / 2;
            if (xp >= threshold(mid)) low = mid; else high = mid - 1;
        }
        return low;
    }
    public static int earnedSkillPoints(int level) { return Math.clamp(level, 1, MAX_LEVEL) / 5; }
}
