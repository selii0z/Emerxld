package fr.selii0z.emerxld.progression;

import java.util.BitSet;

public final class ProfessionProgress {
    private long xp;
    private long discoveries;
    private int collectionClaims;
    private final int[] ranks = new int[SkillCatalog.COUNT];
    private final BitSet claimedRewards = new BitSet(LevelCurve.MAX_LEVEL + 1);
    public long xp() { return xp; }
    public int level() { return LevelCurve.level(xp); }
    public int earnedSkillPoints() { return LevelCurve.earnedSkillPoints(level()); }
    public int[] ranks() { return ranks.clone(); }
    public int spentPoints() { return java.util.Arrays.stream(ranks).sum(); }
    public int availablePoints() { return earnedSkillPoints()-spentPoints(); }
    public boolean upgrade(int branch,int node) {
        if(branch<0||branch>=SkillCatalog.BRANCHES||node<0||node>=SkillCatalog.PER_BRANCH) return false;
        int i=SkillCatalog.index(branch,node);
        if(availablePoints()<=0||ranks[i]>=SkillCatalog.MAX_RANK|| (node>0&&ranks[i-1]<SkillCatalog.MAX_RANK)) return false;
        ranks[i]++; if(ranks[i]==SkillCatalog.MAX_RANK) discover(20+i); return true;
    }
    public void resetSkills() { java.util.Arrays.fill(ranks,0); }
    public void restoreSkills(int[] saved) {
        if(saved.length!=ranks.length) throw new IllegalArgumentException("skill count");
        int spent=0;
        for(int i=0;i<saved.length;i++){
            int r=saved[i];
            if(r<0||r>SkillCatalog.MAX_RANK||(i%SkillCatalog.PER_BRANCH!=0&&r>0&&saved[i-1]!=SkillCatalog.MAX_RANK))
                throw new IllegalArgumentException("invalid skill ranks");
            spent+=r;
        }
        if(spent>earnedSkillPoints()) throw new IllegalArgumentException("skill budget");
        System.arraycopy(saved,0,ranks,0,ranks.length);
    }
    public long grantXp(long amount) {
        if (amount < 0) throw new IllegalArgumentException("negative XP");
        long gained = Math.min(amount, LevelCurve.maxXp() - xp);
        xp += gained;
        refreshMilestones();
        return gained;
    }
    public long discoveries(){return discoveries;}
    public boolean discover(int index){
        if(index<0||index>=50)throw new IllegalArgumentException("collection index");
        long bit=1L<<index;
        boolean fresh=(discoveries&bit)==0;
        discoveries|=bit;return fresh;
    }
    private void refreshMilestones(){
        for(int i=0;i<level()/10;i++)discover(i);
    }
    public void restoreDiscoveries(long mask){
        if(mask<0||(mask>>>50)!=0)throw new IllegalArgumentException("invalid collection mask");
        long milestoneMask=(1L<<20)-1;
        long earnedMilestones=(1L<<(level()/10))-1;
        if((mask&milestoneMask&~earnedMilestones)!=0)throw new IllegalArgumentException("unearned collection milestone");
        discoveries=mask;
        refreshMilestones();
        for(int i=0;i<ranks.length;i++)if(ranks[i]==SkillCatalog.MAX_RANK)discover(20+i);
    }
    public boolean claimReward(int milestone) {
        if (milestone < 1 || milestone > level() || (milestone % 10 != 0 && milestone % 25 != 0)) return false;
        if (claimedRewards.get(milestone)) return false;
        claimedRewards.set(milestone);
        return true;
    }
    public boolean hasReward(int milestone){return milestone>=1&&milestone<=200&&claimedRewards.get(milestone);}
    public long rewardMask(){
        long mask=0; int[] levels=RewardMilestones.levels();
        for(int i=0;i<levels.length;i++)if(hasReward(levels[i]))mask|=1L<<i;
        return mask;
    }
    public void undoReward(int milestone){if(milestone>=1&&milestone<=200)claimedRewards.clear(milestone);}
    public int collectionClaims(){return collectionClaims;}
    public boolean claimCollection(int count){
        if(count<10||count>50||count%10!=0||Long.bitCount(discoveries)<count)return false;
        int bit=1<<(count/10-1);
        if((collectionClaims&bit)!=0)return false;
        collectionClaims|=bit;return true;
    }
    public void undoCollection(int count){if(count>=10&&count<=50&&count%10==0)collectionClaims&=~(1<<(count/10-1));}
    public void restoreCollectionClaims(int mask){
        if(mask<0||(mask&~31)!=0)throw new IllegalArgumentException("invalid collection claims");
        for(int i=0;i<5;i++)if((mask&(1<<i))!=0&&Long.bitCount(discoveries)<(i+1)*10)
            throw new IllegalArgumentException("unearned collection reward");
        collectionClaims=mask;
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
    public void wipe() { xp = 0; claimedRewards.clear(); resetSkills(); discoveries=0; collectionClaims=0; }
}
