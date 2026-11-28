package fr.selii0z.emerxld.quality;
import net.minecraft.ChatFormatting;
public enum CraftQuality {
    COMMON(0,ChatFormatting.GRAY), UNCOMMON(2,ChatFormatting.GREEN),
    RARE(4,ChatFormatting.BLUE), EPIC(6,ChatFormatting.LIGHT_PURPLE),
    LEGENDARY(9,ChatFormatting.GOLD), MYTHIC(12,ChatFormatting.YELLOW),
    TRANSCENDENT(15,ChatFormatting.AQUA);
    private final int maxBonus;
    private final ChatFormatting color;
    CraftQuality(int maxBonus,ChatFormatting color){this.maxBonus=maxBonus;this.color=color;}
    public int maxBonus(){return maxBonus;}
    public ChatFormatting color(){return color;}
    public String translationKey(){return "emerxld.quality."+name().toLowerCase(java.util.Locale.ROOT);}
    public static CraftQuality parse(String id){
        try{return valueOf(id);}catch(IllegalArgumentException ex){return COMMON;}
    }
}
