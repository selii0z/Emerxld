package fr.selii0z.emerxld.workshop;
import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.materials.*;
import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.world.item.*;
import java.util.List;

public final class WorkshopRecipes {
    public record Cost(Item item,int count){
        public Cost { if(count<1)throw new IllegalArgumentException("count"); }
    }
    private WorkshopRecipes(){}
    public static Profession partner(Profession p){
        return switch(p){
            case MINER -> Profession.BLACKSMITH;
            case LUMBERJACK -> Profession.ENGINEER;
            case FARMER -> Profession.HERBALIST;
            case FISHER -> Profession.JEWELER;
            case HUNTER -> Profession.ARMORER;
            case HERBALIST -> Profession.ALCHEMIST;
            case BREEDER -> Profession.FARMER;
            case BLACKSMITH -> Profession.MINER;
            case ARMORER -> Profession.BLACKSMITH;
            case ALCHEMIST -> Profession.HERBALIST;
            case COOK -> Profession.FARMER;
            case JEWELER -> Profession.MINER;
            case ENCHANTER -> Profession.ALCHEMIST;
            case ENGINEER -> Profession.BLACKSMITH;
            case ARCHITECT -> Profession.LUMBERJACK;
        };
    }
    private static Cost material(Profession p,MaterialTier tier,int count){
        return new Cost(ProfessionMaterials.stack(p,tier).getItem(),count);
    }
    public static List<Cost> costs(Profession p,EquipmentTier target){
        Profession other=partner(p);
        return switch(target){
            case PROFESSIONAL -> List.of(new Cost(Items.IRON_INGOT,8),new Cost(Items.EMERALD,4));
            case EXPERT -> List.of(material(p,MaterialTier.RARE,3),material(other,MaterialTier.RARE,1));
            case LEGENDARY -> List.of(material(p,MaterialTier.EPIC,2),material(other,MaterialTier.RARE,3));
            case MYTHIC -> List.of(material(p,MaterialTier.EPIC,3),material(other,MaterialTier.EPIC,2));
            case EMERALD -> List.of(material(p,MaterialTier.MYTHIC,1),material(other,MaterialTier.MYTHIC,1));
        };
    }
}
