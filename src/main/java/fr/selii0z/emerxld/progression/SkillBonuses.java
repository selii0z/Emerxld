package fr.selii0z.emerxld.progression;
import fr.selii0z.emerxld.materials.MaterialTier;

/** Each node has a measurable, rank-scaled effect. Flavor names remain stable. */
public final class SkillBonuses {
    public enum Effect {
        XP(75,"+0,75 % XP / rang"), XP_MAJOR(125,"+1,25 % XP / rang"),
        DISCOVERY(3,"+3 % découverte / rang"), RARE(5,"+5 % rare / rang"),
        EPIC(5,"+5 % épique / rang"), MYTHIC(5,"+5 % mythique / rang"),
        QUALITY(1,"+1 point qualité / rang"), ECONOMY(3,"+3 % économie / rang"),
        FISH(3,"+3 % poisson bonus / rang");
        final int amount;final String description;
        Effect(int amount,String description){this.amount=amount;this.description=description;}
    }
    private static final Effect X=Effect.XP,M=Effect.XP_MAJOR,D=Effect.DISCOVERY,R=Effect.RARE,
        E=Effect.EPIC,Y=Effect.MYTHIC,Q=Effect.QUALITY,C=Effect.ECONOMY,F=Effect.FISH;
    // The positions match the existing 15 node identifiers for each profession.
    private static final Effect[][] EFFECTS={
        {X,R,X,E,M, X,C,M,C,M, D,R,D,E,Y}, // miner
        {X,R,X,D,M, X,C,M,C,M, D,R,D,E,Y}, // lumberjack
        {X,R,D,X,M, X,C,M,C,M, Q,Q,Q,Q,Q}, // farmer
        {X,F,F,X,F, D,R,E,D,Y, D,R,F,E,Y}, // fisher
        {X,R,D,X,M, X,D,M,C,M, D,R,D,E,Y}, // hunter
        {X,R,D,X,M, Q,Q,Q,Q,Q, D,R,D,E,Y}, // herbalist
        {X,D,M,X,M, R,D,E,C,M, D,R,D,E,Y}, // breeder
        {X,C,X,M,C, X,C,M,C,M, Q,Q,Q,Q,Q}, // blacksmith
        {X,C,X,M,C, X,C,M,C,M, Q,Q,Q,Q,Q}, // armorer
        {Q,X,Q,M,Q, Q,C,Q,C,Q, D,R,C,E,Y}, // alchemist
        {X,C,X,M,C, Q,Q,Q,Q,Q, D,C,D,E,Y}, // cook
        {Q,X,Q,M,Q, Q,C,Q,C,Q, D,R,D,E,Y}, // jeweler
        {Q,X,Q,M,Q, X,C,M,C,M, D,R,D,E,Y}, // enchanter
        {X,C,M,C,M, X,C,M,D,M, D,R,D,E,Y}, // engineer
        {X,C,M,X,M, X,C,M,C,M, D,R,C,E,Y} // architect
    };
    private SkillBonuses(){}
    public static Effect effect(Profession p,int branch,int node){return EFFECTS[p.ordinal()][SkillCatalog.index(branch,node)];}
    public static String description(Profession p,int branch,int node){return effect(p,branch,node).description;}
    private static int total(Profession p,int[] ranks,Effect effect){
        if(ranks.length!=SkillCatalog.COUNT)throw new IllegalArgumentException("rank count");
        int total=0;
        for(int i=0;i<ranks.length;i++)if(EFFECTS[p.ordinal()][i]==effect)total+=Math.clamp(ranks[i],0,4)*effect.amount;
        return total;
    }
    public static int xpBasisPoints(Profession p,int[] ranks){return Math.min(3000,total(p,ranks,X)+total(p,ranks,M));}
    public static double discoveryMultiplier(Profession p,MaterialTier tier,int[] ranks){
        Effect e=switch(tier){case RARE -> R;case EPIC -> E;case MYTHIC -> Y;};
        return 1+Math.min(80,total(p,ranks,D)+total(p,ranks,e))/100.0;
    }
    public static int qualityPoints(Profession p,int[] ranks){return Math.min(20,total(p,ranks,Q));}
    public static int savingChance(Profession p,int[] ranks){return Math.min(40,total(p,ranks,C));}
    public static int fishChance(Profession p,int[] ranks){return Math.min(40,total(p,ranks,F));}
}
