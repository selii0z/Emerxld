package fr.selii0z.emerxld.progression;

/**
 * First-pass calibration. Baseline hourly activity assumptions are hypotheses, not telemetry.
 * Stored XP and level thresholds are unchanged.
 */
public final class ProfessionBalance {
    private static final int TARGET_RAW_PER_HOUR=21500;
    // Unscaled XP per active hour, allowing time for travel, ingredients and ordinary gameplay.
    private static final int[] BASE_HOURLY={
        9000, 6000, 6000, 3000, 3600, 1500, 2400, 5000,
        4800, 4500, 4000, 2500, 3000, 6000, 1200
    };
    private ProfessionBalance(){}
    public static int baseline(Profession p){return BASE_HOURLY[p.ordinal()];}
    public static double multiplier(Profession p){return (double)TARGET_RAW_PER_HOUR/baseline(p);}
    public static long scale(Profession p,long raw){
        if(raw<=0)return 0;
        // Bound before multiplication even if a future integration supplies unreasonable XP.
        long safe=Math.min(raw,Long.MAX_VALUE/TARGET_RAW_PER_HOUR-1);
        return Math.max(1,(safe*TARGET_RAW_PER_HOUR+baseline(p)/2)/baseline(p));
    }
    public static double ratePerSecond(Profession p){
        // Bursts are permitted, but continuous XP remains capped independently of boosts.
        return switch(p){
            case MINER,LUMBERJACK,FARMER,HERBALIST,ARCHITECT -> 60.0;
            case HUNTER,FISHER,BREEDER -> 40.0;
            default -> 50.0;
        };
    }
    public static double estimatedHours(Profession p,double averageBonusMultiplier){
        if(!Double.isFinite(averageBonusMultiplier)||averageBonusMultiplier<=0)throw new IllegalArgumentException("bonus");
        return LevelCurve.maxXp()/(baseline(p)*multiplier(p)*averageBonusMultiplier);
    }
}
