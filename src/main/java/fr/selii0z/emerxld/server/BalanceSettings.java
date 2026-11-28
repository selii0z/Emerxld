package fr.selii0z.emerxld.server;

import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.materials.MaterialTier;
import java.util.*;
import java.util.function.Consumer;

/** Immutable validated settings. No game dependencies. */
public final class BalanceSettings {
    private final boolean wipe,skills,gear,advanced;
    private final double global,rate;
    private final int burst;
    private final double[] professions,materials;
    private BalanceSettings(boolean wipe,boolean skills,boolean gear,boolean advanced,double global,double rate,int burst,double[] professions,double[] materials){
        this.wipe=wipe;this.skills=skills;this.gear=gear;this.advanced=advanced;this.global=global;this.rate=rate;this.burst=burst;
        this.professions=professions.clone();this.materials=materials.clone();
    }
    public static Properties defaults(boolean wipe){
        Properties p=new Properties();
        p.setProperty("allow-profile-wipe",Boolean.toString(wipe));
        p.setProperty("skill-bonuses","true");p.setProperty("gear-bonuses","true");p.setProperty("advanced-skills","true");
        p.setProperty("xp.global","1.0");p.setProperty("anti-abuse.rate-multiplier","1.0");p.setProperty("anti-abuse.burst-seconds","30");
        for(Profession job:Profession.values())p.setProperty("xp."+job.id(),"1.0");
        for(MaterialTier tier:MaterialTier.values())p.setProperty("materials."+tier.id(),"1.0");
        return p;
    }
    public static BalanceSettings parse(Properties p,boolean defaultWipe,Consumer<String> warn){
        double[] jobs=new double[Profession.values().length], mats=new double[MaterialTier.values().length];
        for(Profession job:Profession.values())jobs[job.ordinal()]=number(p,"xp."+job.id(),1,0,10,warn);
        for(MaterialTier tier:MaterialTier.values())mats[tier.ordinal()]=number(p,"materials."+tier.id(),1,0,10,warn);
        return new BalanceSettings(bool(p,"allow-profile-wipe",defaultWipe,warn),bool(p,"skill-bonuses",true,warn),
            bool(p,"gear-bonuses",true,warn),bool(p,"advanced-skills",true,warn),number(p,"xp.global",1,0,10,warn),
            number(p,"anti-abuse.rate-multiplier",1,.1,10,warn),integer(p,"anti-abuse.burst-seconds",30,1,120,warn),jobs,mats);
    }
    private static double number(Properties p,String key,double def,double min,double max,Consumer<String> warn){
        String v=p.getProperty(key);if(v==null)return def;
        try{double d=Double.parseDouble(v.trim());if(Double.isFinite(d)&&d>=min&&d<=max)return d;}catch(NumberFormatException ignored){}
        warn.accept("Invalid "+key+"; using "+def);return def;
    }
    private static int integer(Properties p,String key,int def,int min,int max,Consumer<String> warn){
        String v=p.getProperty(key);if(v==null)return def;
        try{int i=Integer.parseInt(v.trim());if(i>=min&&i<=max)return i;}catch(NumberFormatException ignored){}
        warn.accept("Invalid "+key+"; using "+def);return def;
    }
    private static boolean bool(Properties p,String key,boolean def,Consumer<String> warn){
        String v=p.getProperty(key);if(v==null)return def;
        if(v.trim().equalsIgnoreCase("true"))return true;if(v.trim().equalsIgnoreCase("false"))return false;
        warn.accept("Invalid "+key+"; using safe default");
        return key.equals("allow-profile-wipe")?false:def;
    }
    public boolean wipeAllowed(){return wipe;}
    public boolean skillBonuses(){return skills;}
    public boolean gearBonuses(){return gear;}
    public boolean advancedSkills(){return advanced;}
    public double rateMultiplier(){return rate;}
    public int burstSeconds(){return burst;}
    public double materialMultiplier(MaterialTier tier){return materials[tier.ordinal()];}
    public double xpMultiplier(Profession p){return Math.min(20,global*professions[p.ordinal()]);}
    public long scaleXp(Profession p,long xp){
        if(xp<=0||xpMultiplier(p)==0)return 0;
        return Math.max(1,Math.round(Math.min(xp,Long.MAX_VALUE/20)*xpMultiplier(p)));
    }
}
