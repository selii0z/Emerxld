package fr.selii0z.emerxld.quality;
/** Interpolate from beginner to the agreed level-200 specialist distribution. */
public final class QualityRoll {
    private static final double[] START={85,13,2,0,0,0,0};
    private static final double[] END={10,15,30,25,15,4,1};
    private QualityRoll(){}
    public static double[] probabilities(int level,int qualityPoints){
        double mastery=Math.clamp((level-1)/199.0,0,1)*(.65+.35*Math.clamp(qualityPoints,0,20)/20.0);
        double[] weights=new double[7];
        for(int i=0;i<weights.length;i++)weights[i]=START[i]+mastery*(END[i]-START[i]);
        return weights;
    }
    public static int roll(int level,int points,double uniform){
        if(!Double.isFinite(uniform)||uniform<0||uniform>=1)throw new IllegalArgumentException("random draw");
        double target=uniform*100;
        double[] p=probabilities(level,points);
        for(int i=0;i<p.length;i++){target-=p[i];if(target<0)return i;}
        return p.length-1;
    }
}
