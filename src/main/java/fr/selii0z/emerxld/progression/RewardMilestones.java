package fr.selii0z.emerxld.progression;
public final class RewardMilestones {
    private static final int[] LEVELS=java.util.stream.IntStream.rangeClosed(1,200).filter(n->n%10==0||n%25==0).toArray();
    private RewardMilestones(){}
    public static int[] levels(){return LEVELS.clone();}
    public static String title(int mastered){
        if(mastered>=15)return "Grand Maître d'Émeraude";
        if(mastered>=10)return "Artisan mythique";
        if(mastered>=5)return "Artisan légendaire";
        if(mastered>=3)return "Maître artisan";
        if(mastered>=1)return "Virtuose";
        return "Apprenti artisan";
    }
}
