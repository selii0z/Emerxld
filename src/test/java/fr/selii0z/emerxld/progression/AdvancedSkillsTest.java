package fr.selii0z.emerxld.progression;
public final class AdvancedSkillsTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        int[] ranks=new int[15];
        for(int r=0;r<=4;r++){
            ranks[1]=r;ranks[8]=r;ranks[9]=r;
            for(var p:Profession.values())check(AdvancedSkills.harvestChance(p,ranks)==(p==Profession.MINER||p==Profession.LUMBERJACK||p==Profession.FARMER||p==Profession.HERBALIST?5*r:0));
            check(AdvancedSkills.trunkLimit(ranks)==r);
            check(AdvancedSkills.replantChance(ranks)==25*r);
            check(AdvancedSkills.breedingCooldownReduction(ranks)==600*r);
        }
    }
}
