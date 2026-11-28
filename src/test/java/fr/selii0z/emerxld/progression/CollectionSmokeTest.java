package fr.selii0z.emerxld.progression;
public final class CollectionSmokeTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        var p=new ProfessionProgress();
        p.grantXp(Long.MAX_VALUE);check(Long.bitCount(p.discoveries())==20);
        for(int i=35;i<50;i++)check(p.discover(i));
        check(!p.discover(49));
        for(int b=0;b<2;b++)for(int n=0;n<5;n++)for(int r=0;r<4;r++)check(p.upgrade(b,n));
        check(Long.bitCount(p.discoveries())==45);
        p.resetSkills();check(Long.bitCount(p.discoveries())==45);
        for(int n=0;n<5;n++)for(int r=0;r<4;r++)check(p.upgrade(2,n));
        check(Long.bitCount(p.discoveries())==50);
        var other=new ProfessionProgress();other.restore(p.xp(),new int[0]);other.restoreDiscoveries(p.discoveries());
        check(Long.bitCount(other.discoveries())==50);
        other.wipe();check(other.discoveries()==0);
    }
}
