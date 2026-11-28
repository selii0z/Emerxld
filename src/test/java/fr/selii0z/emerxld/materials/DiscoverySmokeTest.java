package fr.selii0z.emerxld.materials;
public final class DiscoverySmokeTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        check(DiscoveryChance.chance(MaterialTier.RARE,74,20,10)==0);
        check(DiscoveryChance.chance(MaterialTier.MYTHIC,174,20,10)==0);
        check(DiscoveryChance.chance(MaterialTier.RARE,200,20,0)==0);
        double base=DiscoveryChance.chance(MaterialTier.RARE,200,0,10);
        check(Math.abs(base-0.006)<0.000001);
        check(DiscoveryChance.chance(MaterialTier.RARE,200,20,10)>base);
        check(DiscoveryChance.chance(MaterialTier.RARE,200,20,100)==DiscoveryChance.chance(MaterialTier.RARE,200,20,100000));
        check(DiscoveryChance.chance(MaterialTier.MYTHIC,200,20,10)<base);
    }
}
