package fr.selii0z.emerxld.progression;
public final class ArtisanSkillsTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        int[] ranks=new int[15];
        for(int r=0;r<=4;r++){
            ranks[4]=r;ranks[5]=r;ranks[8]=r;
            check(AdvancedSkills.gemCost(ranks)==(r==0?0:6-r));
            check(AdvancedSkills.lapisRefundChance(ranks)==5*r);
            check(AdvancedSkills.engineeringChance(ranks)==5*r);
            check(AdvancedSkills.surveyRange(ranks)==16*r);
        }
        check(AdvancedSkills.description(Profession.JEWELER,0,4)!=null);
        check(AdvancedSkills.description(Profession.ARCHITECT,1,0)!=null);
    }
}
