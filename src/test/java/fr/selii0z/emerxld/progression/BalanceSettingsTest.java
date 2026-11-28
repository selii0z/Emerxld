package fr.selii0z.emerxld.progression;
import fr.selii0z.emerxld.server.BalanceSettings;
import fr.selii0z.emerxld.materials.MaterialTier;
import java.util.*;
public final class BalanceSettingsTest{
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Properties p=BalanceSettings.defaults(false);
        var s=BalanceSettings.parse(p,false,x->{throw new AssertionError(x);});
        for(Profession job:Profession.values())check(s.scaleXp(job,100)==100);
        check(!s.wipeAllowed()&&s.skillBonuses()&&s.gearBonuses()&&s.advancedSkills());
        p.setProperty("xp.global","2");p.setProperty("xp.miner","3");p.setProperty("xp.fisher","0");
        p.setProperty("materials.rare","0");p.setProperty("advanced-skills","false");
        s=BalanceSettings.parse(p,false,x->{throw new AssertionError(x);});
        check(s.scaleXp(Profession.MINER,100)==600&&s.scaleXp(Profession.FISHER,100)==0);
        check(s.materialMultiplier(MaterialTier.RARE)==0&&!s.advancedSkills());
        p.setProperty("xp.global","NaN");p.setProperty("anti-abuse.rate-multiplier","0");p.setProperty("allow-profile-wipe","oops");
        List<String> warnings=new ArrayList<>();s=BalanceSettings.parse(p,true,warnings::add);
        check(warnings.size()==3&&!s.wipeAllowed()&&s.rateMultiplier()==1&&s.scaleXp(Profession.MINER,100)==300);
        p.setProperty("xp.global","10");p.setProperty("xp.miner","10");s=BalanceSettings.parse(p,false,x->{});
        check(s.xpMultiplier(Profession.MINER)==20&&s.scaleXp(Profession.MINER,Long.MAX_VALUE)>0);
    }
}
