package fr.selii0z.emerxld.materials;
public final class DiscoveryChance {
    private DiscoveryChance(){}
    /** One opportunity per accepted action, scaled by the unboosted XP and capped at 10 opportunities. */
    public static double chance(MaterialTier tier,int level,int branchPoints,long rawAccepted){
        if(level<tier.level()||rawAccepted<=0)return 0;
        double base=tier.chance()*(1+Math.clamp(branchPoints,0,20)*0.025);
        double opportunities=Math.min(10,rawAccepted/10.0);
        return -Math.expm1(opportunities*Math.log1p(-base));
    }
}
