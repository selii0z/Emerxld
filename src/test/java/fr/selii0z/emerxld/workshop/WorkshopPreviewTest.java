package fr.selii0z.emerxld.workshop;
public final class WorkshopPreviewTest{
    public static void main(String[] args){
        for(int floor=0;floor<7;floor++)for(int level=1;level<=200;level++){
            var p=WorkshopPreview.probabilities(level,10,floor,false);
            double sum=0;for(int i=0;i<7;i++){sum+=p[i];if(i<floor&&p[i]!=0)throw new AssertionError();}
            if(Math.abs(sum-100)>1e-8)throw new AssertionError();
            var c=WorkshopPreview.probabilities(level,10,floor,true);
            if(c[floor]!=100)throw new AssertionError();
        }
    }
}
