package fr.selii0z.emerxld.progression;

import java.util.BitSet;

/** Server-side domain model; persistence and networking are separate. */
public final class ProfessionProgress {
    private long xp;
    private final BitSet claimedRewards = new BitSet(LevelCurve.MAX_LEVEL + 1);
    public long xp() { return xp; }
    public int level() { return LevelCurve.level(xp); }
    public int earnedSkillPoints() { return LevelCurve.earnedSkillPoints(level()); }
    public long grantXp(long amount) {
        if (amount < 0) throw new IllegalArgumentException("negative XP");
        long gained = Math.min(amount, LevelCurve.maxXp() - xp);
        xp += gained;
        return gained;
    }
    public boolean claimReward(int milestone) {
        if (milestone < 1 || milestone > level() || (milestone % 10 != 0 && milestone % 25 != 0)) return false;
        if (claimedRewards.get(milestone)) return false;
        claimedRewards.set(milestone);
        return true;
    }
    public void wipe() { xp = 0; claimedRewards.clear(); }
}
