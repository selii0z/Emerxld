package fr.selii0z.emerxld.workshop;
import fr.selii0z.emerxld.quality.QualityRoll;
/** Result distribution including the quality floor from the previous item. */
public final class WorkshopPreview{
    private WorkshopPreview(){}
    public static double[] probabilities(int level,int points,int floor,boolean conversion){
        int minimum=Math.clamp(floor,0,6);
        if(conversion){double[] p=new double[7];p[minimum]=100;return p;}
        double[] p=QualityRoll.probabilities(level,points);
        for(int i=0;i<minimum;i++){p[minimum]+=p[i];p[i]=0;}
        return p;
    }
}
