package fr.selii0z.emerxld.progression;

import java.util.BitSet;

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
    public int[] claimedMilestones() { return claimedRewards.stream().toArray(); }
    public void restore(long savedXp, int[] milestones) {
        if (savedXp < 0 || savedXp > LevelCurve.maxXp()) throw new IllegalArgumentException("invalid XP");
        BitSet validated = new BitSet();
        for (int m : milestones) {
            if (m < 1 || m > LevelCurve.level(savedXp) || (m % 10 != 0 && m % 25 != 0) || validated.get(m))
                throw new IllegalArgumentException("invalid milestone: " + m);
            validated.set(m);
        }
        xp = savedXp;
        claimedRewards.clear();
        claimedRewards.or(validated);
    }
    public void wipe() { xp = 0; claimedRewards.clear(); }
}
