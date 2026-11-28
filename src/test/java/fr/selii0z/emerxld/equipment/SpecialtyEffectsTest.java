package fr.selii0z.emerxld.equipment;
import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.materials.MaterialTier;
public final class SpecialtyEffectsTest{
    private static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        for(Profession p:Profession.values())for(EquipmentTier t:EquipmentTier.values())for(MaterialTier m:MaterialTier.values()){
            double v=SpecialtyEffects.discoveryMultiplier(p,m,t);
            check(v>=1&&v<=1.5);
            check(SpecialtyEffects.discoveryMultiplier(p,m,null)==1);
            check(SpecialtyEffects.qualityPoints(p,t)<=10);
        }
        check(SpecialtyEffects.discoveryMultiplier(Profession.HUNTER,MaterialTier.MYTHIC,EquipmentTier.EMERALD)==1.5);
        check(SpecialtyEffects.discoveryMultiplier(Profession.COOK,MaterialTier.RARE,EquipmentTier.EMERALD)==1);
        check(SpecialtyEffects.qualityPoints(Profession.JEWELER,EquipmentTier.EMERALD)==10);
    }
}
