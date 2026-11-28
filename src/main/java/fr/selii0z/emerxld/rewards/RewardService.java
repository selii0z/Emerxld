package fr.selii0z.emerxld.rewards;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.util.FakePlayer;
import java.io.IOException;

public final class RewardService {
    private RewardService(){}
    public static void claim(ServerPlayer player,Profession profession,int milestone,boolean collection){
        if(player.isCreative()||player.isSpectator()||player instanceof FakePlayer)return;
        var items=RewardCatalog.items(profession,milestone,collection);
        if(items.isEmpty())return;
        try{
            ProfessionProgress progress=ProfileLifecycle.profile(player).get(profession);
            boolean accepted=collection?progress.claimCollection(milestone):progress.claimReward(milestone);
            if(!accepted)return;
            try{ProfileLifecycle.saveNow(player);}
            catch(IOException ex){
                if(collection)progress.undoCollection(milestone);else progress.undoReward(milestone);
                throw ex;
            }
            for(var stack:items){
                var name=stack.getHoverName().copy();
                int count=stack.getCount();
                player.getInventory().add(stack);
                if(!stack.isEmpty())player.drop(stack,false);
                player.sendSystemMessage(Component.literal("EMERXLD — Récompense : "+count+" × ").append(name));
            }
        }catch(IOException ex){
            player.sendSystemMessage(Component.literal("EMERXLD — Sauvegarde indisponible, récompense non distribuée."));
        }
    }
}
