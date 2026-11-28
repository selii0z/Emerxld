package fr.selii0z.emerxld.progression;
public final class AdvancedCraftSkillsTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        int[] ranks=new int[15];
        for(int r=0;r<=4;r++){
            ranks[1]=r;ranks[2]=r;ranks[6]=r;ranks[9]=r;
            check(AdvancedSkills.huntingChance(ranks)==5*r);
            check(AdvancedSkills.repairPercent(Profession.BLACKSMITH,ranks)==5*r);
            check(AdvancedSkills.repairPercent(Profession.ARMORER,ranks)==5*r);
            check(AdvancedSkills.repairPercent(Profession.FARMER,ranks)==0);
            check(AdvancedSkills.potionDurationPercent(ranks)==5*r);
            check(AdvancedSkills.foodSaturation(ranks)==.5f*r);
            check(AdvancedSkills.extendedDuration(1000,5*r)==1000+50*r);
            check(AdvancedSkills.repairAmount(1000,30,5*r)==(r==0?0:30));
            check(AdvancedSkills.repairAmount(1000,900,5*r)==50*r);
        }
        check(AdvancedSkills.extendedDuration(-1,20)==-1);
        check(AdvancedSkills.extendedDuration(Integer.MAX_VALUE,20)==Integer.MAX_VALUE);
        check(AdvancedSkills.repairAmount(4000,2000,100)==800);
    }
}
