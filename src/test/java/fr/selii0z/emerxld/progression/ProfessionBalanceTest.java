package fr.selii0z.emerxld.progression;
public final class ProfessionBalanceTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(Profession p:Profession.values()){
            check(ProfessionBalance.scale(p,0)==0);
            check(ProfessionBalance.scale(p,1)>0);
            check(ProfessionBalance.scale(p,Long.MAX_VALUE)>0);
            check(ProfessionBalance.scale(p,ProfessionBalance.baseline(p))==21500);
            double hours=ProfessionBalance.estimatedHours(p,1.35);
            check(hours>=80&&hours<=120);
            check(ProfessionBalance.ratePerSecond(p)*3600>21500*1.35);
        }
        check(LevelCurve.threshold(200)==LevelCurve.maxXp());
    }
}
