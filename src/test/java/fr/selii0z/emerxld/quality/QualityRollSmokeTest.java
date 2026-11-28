package fr.selii0z.emerxld.quality;
public final class QualityRollSmokeTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        double[] p=QualityRoll.probabilities(200,20);
        double[] expected={10,15,30,25,15,4,1};
        for(int i=0;i<7;i++)check(Math.abs(p[i]-expected[i])<1e-8);
        for(int level=1;level<=200;level++)for(int points=0;points<=20;points++){
            double sum=0;
            for(double value:QualityRoll.probabilities(level,points)){check(value>=0);sum+=value;}
            check(Math.abs(sum-100)<1e-8);
        }
        check(QualityRoll.roll(200,20,.995)==6);
        check(QualityRoll.roll(200,20,0)==0);
        check(QualityRoll.roll(1,0,.999)==2);
    }
}
