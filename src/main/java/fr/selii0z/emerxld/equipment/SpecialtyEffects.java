package fr.selii0z.emerxld.equipment;
import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.materials.MaterialTier;

/** Extra bonuses only while matching level-gated equipment is held. */
public final class SpecialtyEffects {
    public enum Effect {
        NONE, ALL_MATERIALS, RARE_MATERIALS, EPIC_MATERIALS, MYTHIC_MATERIALS, QUALITY;
        public String id(){return name().toLowerCase(java.util.Locale.ROOT);}
    }
    private SpecialtyEffects(){}
    public static Effect effect(Profession p){
        return switch(p){
            case HUNTER,BREEDER -> Effect.ALL_MATERIALS;
            case ALCHEMIST,ARCHITECT -> Effect.RARE_MATERIALS;
            case COOK,ENGINEER -> Effect.EPIC_MATERIALS;
            case ENCHANTER -> Effect.MYTHIC_MATERIALS;
            case BLACKSMITH,ARMORER,JEWELER -> Effect.QUALITY;
            default -> Effect.NONE;
        };
    }
    public static int percent(EquipmentTier t){return t==null?0:(t.ordinal()+1)*10;}
    public static double discoveryMultiplier(Profession p,MaterialTier material,EquipmentTier t){
        boolean applies=switch(effect(p)){
            case ALL_MATERIALS -> true;
            case RARE_MATERIALS -> material==MaterialTier.RARE;
            case EPIC_MATERIALS -> material==MaterialTier.EPIC;
            case MYTHIC_MATERIALS -> material==MaterialTier.MYTHIC;
            default -> false;
        };
        return applies?1+percent(t)/100.0:1;
    }
    /** Each 10 percent of a fully trained 20-point quality branch grants 2 virtual points. */
    public static int qualityPoints(Profession p,EquipmentTier t){return effect(p)==Effect.QUALITY?percent(t)/5:0;}
}
