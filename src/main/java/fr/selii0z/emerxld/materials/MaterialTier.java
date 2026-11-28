package fr.selii0z.emerxld.materials;
public enum MaterialTier {
    RARE(75,0.006,"Rare"), EPIC(125,0.002,"Épique"), MYTHIC(175,0.0005,"Mythique");
    private final int level;
    private final double chance;
    private final String label;
    MaterialTier(int level,double chance,String label){this.level=level;this.chance=chance;this.label=label;}
    public int level(){return level;}
    public double chance(){return chance;}
    public String label(){return label;}
    public String id(){return name().toLowerCase(java.util.Locale.ROOT);}
}
