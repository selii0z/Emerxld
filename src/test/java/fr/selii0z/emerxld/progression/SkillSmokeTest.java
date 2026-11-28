package fr.selii0z.emerxld.progression;
public final class SkillSmokeTest {
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        ProfessionProgress p=new ProfessionProgress();
        check(!p.upgrade(0,0));
        p.grantXp(Long.MAX_VALUE);
        check(p.availablePoints()==40);
        check(!p.upgrade(0,1));
        for(int b=0;b<2;b++)for(int n=0;n<5;n++)for(int r=0;r<4;r++)check(p.upgrade(b,n));
        check(p.availablePoints()==0);
        check(!p.upgrade(2,0));
        ProfessionProgress other=new ProfessionProgress();
        other.restore(p.xp(),new int[0]);other.restoreSkills(p.ranks());
        check(other.spentPoints()==40);
        other.resetSkills();check(other.availablePoints()==40);
        p.wipe();check(p.spentPoints()==0&&p.level()==1);
        for(Profession profession:Profession.values())for(int b=0;b<3;b++)for(int n=0;n<5;n++)check(!SkillCatalog.name(profession,b,n).isBlank());
    }
}
