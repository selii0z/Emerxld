package fr.selii0z.emerxld.collection;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.materials.*;
import fr.selii0z.emerxld.quality.*;
import net.minecraft.network.chat.Component;

public final class CollectionCatalog {
    public static final int COUNT=50;
    private CollectionCatalog(){}
    public static String label(Profession p,int index){
        if(index<0||index>=COUNT)throw new IllegalArgumentException("collection index");
        if(index<20)return "Atteindre le niveau "+((index+1)*10);
        if(index<35){int skill=index-20;return "Maîtriser : "+SkillCatalog.name(p,skill/5,skill%5);}
        if(index<38)return "Découvrir : "+ProfessionMaterials.stack(p,MaterialTier.values()[index-35]).getHoverName().getString();
        if(index<43)return "Fabriquer : "+ProfessionalEquipment.stack(p,EquipmentTier.values()[index-38]).getHoverName().getString();
        return "Qualité : "+Component.translatable(CraftQuality.values()[index-43].translationKey()).getString();
    }
}
