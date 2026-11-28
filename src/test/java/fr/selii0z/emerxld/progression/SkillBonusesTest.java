package fr.selii0z.emerxld.progression;
import fr.selii0z.emerxld.materials.MaterialTier;
public final class SkillBonusesTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(Profession p:Profession.values()){
            int[] ranks=new int[15];
            check(SkillBonuses.xpBasisPoints(p,ranks)==0);
            check(SkillBonuses.savingChance(p,ranks)==0);
            check(SkillBonuses.qualityPoints(p,ranks)==0);
            check(SkillBonuses.fishChance(p,ranks)==0);
            for(int i=0;i<15;i++){
                check(!SkillBonuses.description(p,i/5,i%5).isBlank());
                ranks[i]=4;
                switch(SkillBonuses.effect(p,i/5,i%5)){
                    case XP,XP_MAJOR -> check(SkillBonuses.xpBasisPoints(p,ranks)>0);
                    case DISCOVERY,RARE,EPIC,MYTHIC -> {
                        boolean boosted=false;
                        for(var t:MaterialTier.values())boosted|=SkillBonuses.discoveryMultiplier(p,t,ranks)>1;
                        check(boosted);
                    }
                    case QUALITY -> check(SkillBonuses.qualityPoints(p,ranks)>0);
                    case ECONOMY -> check(SkillBonuses.savingChance(p,ranks)>0);
                    case FISH -> check(SkillBonuses.fishChance(p,ranks)>0);
                }
                ranks[i]=0;
            }
            java.util.Arrays.fill(ranks,4);
            check(SkillBonuses.xpBasisPoints(p,ranks)<=3000);
            check(SkillBonuses.savingChance(p,ranks)<=40);
            check(SkillBonuses.qualityPoints(p,ranks)<=20);
            check(SkillBonuses.fishChance(p,ranks)<=40);
            for(var tier:MaterialTier.values())check(SkillBonuses.discoveryMultiplier(p,tier,ranks)<=1.8);
        }
        check(SkillBonuses.effect(Profession.FISHER,0,1)==SkillBonuses.Effect.FISH);
    }
}
