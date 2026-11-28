package fr.selii0z.emerxld.rewards;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.materials.*;
import net.minecraft.world.item.*;
import java.util.*;

public final class RewardCatalog {
    private RewardCatalog(){}
    public static List<ItemStack> items(Profession p,int value,boolean collection){
        if(collection){
            return switch(value){
                case 10 -> List.of(new ItemStack(Items.EMERALD,4));
                case 20 -> List.of(new ItemStack(Items.EMERALD,8));
                case 30 -> List.of(new ItemStack(Items.DIAMOND,4));
                case 40 -> List.of(ProfessionMaterials.stack(p,MaterialTier.EPIC));
                case 50 -> List.of(ProfessionMaterials.stack(p,MaterialTier.MYTHIC),new ItemStack(Items.DIAMOND,8));
                default -> List.of();
            };
        }
        if(value<1||value>200||(value%10!=0&&value%25!=0))return List.of();
        for(EquipmentTier t:EquipmentTier.values())if(t.level()==value){
            if(value==175)return List.of(ProfessionalEquipment.stack(p,t),ProfessionMaterials.stack(p,MaterialTier.MYTHIC));
            return List.of(ProfessionalEquipment.stack(p,t));
        }
        if(value==75)return List.of(ProfessionMaterials.stack(p,MaterialTier.RARE));
        if(value==125)return List.of(ProfessionMaterials.stack(p,MaterialTier.EPIC));
        return List.of(new ItemStack(Items.EMERALD,Math.max(1,value/20)));
    }
}
