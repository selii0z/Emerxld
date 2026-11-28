package fr.selii0z.emerxld.equipment;
public final class ToolStats {
    private ToolStats(){}
    private static final int[] LIFE={1600,2000,2400,3000,4000};
    private static final int[] SMALL_LIFE={128,192,256,384,512};
    private static final float[] SPEED={8,9,10,11,12};
    public static int durability(EquipmentTier tier){return LIFE[tier.ordinal()];}
    public static int smallDurability(EquipmentTier tier){return SMALL_LIFE[tier.ordinal()];}
    public static float speed(EquipmentTier tier){return SPEED[tier.ordinal()];}
    public static int fishChance(EquipmentTier tier){return (tier.ordinal()+1)*4;}
}
