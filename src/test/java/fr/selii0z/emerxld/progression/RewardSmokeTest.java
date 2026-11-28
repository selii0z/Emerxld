package fr.selii0z.emerxld.progression;
public final class RewardSmokeTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var p=new ProfessionProgress();
        check(!p.claimReward(10));check(!p.claimCollection(10));
        p.grantXp(Long.MAX_VALUE);
        check(RewardMilestones.levels().length==24);
        for(int n:RewardMilestones.levels()){check(p.claimReward(n));check(!p.claimReward(n));}
        check(Long.bitCount(p.rewardMask())==24);
        check(p.claimCollection(10));check(!p.claimCollection(10));check(p.claimCollection(20));check(!p.claimCollection(30));
        p.undoCollection(20);check(p.claimCollection(20));
        var other=new ProfessionProgress();other.restore(p.xp(),p.claimedMilestones());other.restoreDiscoveries(p.discoveries());other.restoreCollectionClaims(p.collectionClaims());
        check(!other.claimCollection(10));check(!other.claimReward(200));other.wipe();check(other.rewardMask()==0&&other.collectionClaims()==0);
        check(RewardMilestones.title(15).equals("Grand Maître d'Émeraude"));
    }
}
