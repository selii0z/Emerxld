package fr.selii0z.emerxld.progression;
/** Additive rank-scaled advanced actions. Retains the previous passive effect. */
public final class AdvancedSkills {
    private AdvancedSkills(){}
    private static int rank(int[] ranks,int branch,int node){return Math.clamp(ranks[SkillCatalog.index(branch,node)],0,4);}
    public static int harvestChance(Profession p,int[] ranks){
        return switch(p){case MINER,LUMBERJACK,FARMER,HERBALIST -> 5*rank(ranks,0,1);default -> 0;};
    }
    public static int trunkLimit(int[] ranks){return rank(ranks,1,4);}
    public static int replantChance(int[] ranks){return 25*rank(ranks,1,3);}
    public static int breedingCooldownReduction(int[] ranks){return 600*rank(ranks,0,1);}
    public static String description(Profession p,int b,int n){
        if(b==0&&n==1)switch(p){
            case MINER,LUMBERJACK,FARMER,HERBALIST: return "+5 % butin bonus / rang";
            case BREEDER: return "-30 s reproduction / rang";
            default: break;
        }
        if(p==Profession.LUMBERJACK&&b==1&&n==4)return "+1 rondin proche / rang";
        if(p==Profession.FARMER&&b==1&&n==3)return "+25 % replantation / rang";
        return null;
    }
}
