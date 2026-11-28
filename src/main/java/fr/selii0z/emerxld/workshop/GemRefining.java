package fr.selii0z.emerxld.workshop;

import fr.selii0z.emerxld.materials.*;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.io.IOException;

final class GemRefining {
    private GemRefining(){}
    static boolean interact(PlayerInteractEvent.RightClickBlock e,WorkshopBlock workshop){
        if(workshop.profession()!=Profession.JEWELER)return false;
        ItemStack held=e.getItemStack();
        if(held.isEmpty()||held.has(DataComponents.CUSTOM_DATA)||held.has(DataComponents.CUSTOM_NAME))return false;
        MaterialTier output;
        if(held.is(ProfessionMaterials.stack(Profession.JEWELER,MaterialTier.RARE).getItem()))output=MaterialTier.EPIC;
        else if(held.is(ProfessionMaterials.stack(Profession.JEWELER,MaterialTier.EPIC).getItem()))output=MaterialTier.MYTHIC;
        else return false;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer p)||p instanceof FakePlayer||p.isCreative()||p.isSpectator())return true;
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses()){
            p.sendSystemMessage(Component.literal("EMERXLD — Service désactivé sur ce serveur."));return true;
        }
        try{
            var progress=ProfileLifecycle.profile(p).get(Profession.JEWELER);
            int cost=AdvancedSkills.gemCost(progress.ranks());
            if(cost==0){tell(p,"Compétence Gemme parfaite requise.");return true;}
            if(progress.level()<output.level()){tell(p,"Niveau "+output.level()+" requis.");return true;}
            ItemStack result=ProfessionMaterials.stack(Profession.JEWELER,output);
            if(!p.isShiftKeyDown()){tell(p,"Raffinage : "+cost+" gemmes contre "+result.getHoverName().getString()+". Accroupis-toi et fais clic droit.");return true;}
            if(held.getCount()<cost){tell(p,"Il faut "+cost+" gemmes en main.");return true;}
            held.shrink(cost);
            p.getInventory().add(result);
            if(!result.isEmpty())p.drop(result,false);
            p.getInventory().setChanged();
            tell(p,"Gemme raffinée !");
            // Refining is not a natural discovery and grants no discovery credit or XP.
        }catch(IOException ex){tell(p,"Profil indisponible.");}
        return true;
    }
    private static void tell(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("EMERXLD — "+text));}
}
