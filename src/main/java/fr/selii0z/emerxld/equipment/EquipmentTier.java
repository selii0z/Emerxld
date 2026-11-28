package fr.selii0z.emerxld.equipment;
public enum EquipmentTier {
    PROFESSIONAL(50,5), EXPERT(100,10), LEGENDARY(150,15), MYTHIC(175,20), EMERALD(200,25);
    private final int level, xpPercent;
    EquipmentTier(int level,int xpPercent){this.level=level;this.xpPercent=xpPercent;}
    public int level(){return level;}
    public int xpPercent(){return xpPercent;}
    public String id(){return name().toLowerCase(java.util.Locale.ROOT);}
}
