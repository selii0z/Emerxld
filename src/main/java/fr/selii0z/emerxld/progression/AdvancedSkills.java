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
    public static int huntingChance(int[] ranks){return 5*rank(ranks,0,1);}
    public static int repairPercent(Profession p,int[] ranks){
        return switch(p){case BLACKSMITH,ARMORER -> 5*rank(ranks,1,1);default -> 0;};
    }
    public static int potionDurationPercent(int[] ranks){return 5*rank(ranks,1,4);}
    public static float foodSaturation(int[] ranks){return 0.5f*rank(ranks,0,2);}
    public static int repairAmount(int maxDamage,int damage,int percent){
        if(maxDamage<=0||damage<=0||percent<=0)return 0;
        return (int)Math.min(damage,Math.max(1,(long)maxDamage*Math.min(20,percent)/100));
    }
    public static int extendedDuration(int duration,int percent){
        if(duration<=0||percent<=0)return duration;
        return (int)Math.min(Integer.MAX_VALUE,(long)duration+(long)duration*Math.min(20,percent)/100);
    }
    public static int gemCost(int[] ranks){
        int r=rank(ranks,0,4);return r==0?0:6-r;
    }
    public static int lapisRefundChance(int[] ranks){return 5*rank(ranks,1,0);}
    public static int engineeringChance(int[] ranks){return 5*rank(ranks,1,3);}
    public static int surveyRange(int[] ranks){return 16*rank(ranks,1,0);}
    public static String description(Profession p,int b,int n){
        if(b==0&&n==1)switch(p){
            case MINER,LUMBERJACK,FARMER,HERBALIST: return "+5 % butin bonus / rang";
            case BREEDER: return "-30 s reproduction / rang";
            case HUNTER: return "+5 % butin bonus / rang";
            default: break;
        }
        if(p==Profession.LUMBERJACK&&b==1&&n==4)return "+1 rondin proche / rang";
        if(p==Profession.FARMER&&b==1&&n==3)return "+25 % replantation / rang";
        if((p==Profession.BLACKSMITH||p==Profession.ARMORER)&&b==1&&n==1)return "+5 % réparation / rang";
        if(p==Profession.ALCHEMIST&&b==1&&n==4)return "+5 % durée potion / rang";
        if(p==Profession.COOK&&b==0&&n==2)return "+0,5 saturation / rang";
        if(p==Profession.JEWELER&&b==0&&n==4)return "Raffinage : coût 6 - rang";
        if(p==Profession.ENCHANTER&&b==1&&n==0)return "+5 % remboursement lapis";
        if(p==Profession.ENGINEER&&b==1&&n==3)return "+5 % composant bonus";
        if(p==Profession.ARCHITECT&&b==1&&n==0)return "+16 blocs de mesure / rang";
        return null;
    }
}
