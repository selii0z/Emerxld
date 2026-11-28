package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.equipment.ProfessionalTools;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.io.IOException;
import java.util.*;

final class ArtisanSkills {
    private record Point(ServerLevel level,BlockPos pos,long expires){}
    private static final Map<ServerPlayer,Point> POINTS=new WeakHashMap<>();
    private ArtisanSkills(){}
    static void register(){NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,ArtisanSkills::survey);}
    static void enchant(ServerPlayer p){
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses())return;
        try{
            int chance=AdvancedSkills.lapisRefundChance(ProfileLifecycle.profile(p).get(Profession.ENCHANTER).ranks());
            if(p.getRandom().nextInt(100)<chance)give(p,new ItemStack(Items.LAPIS_LAZULI));
        }catch(IOException ignored){}
    }
    static void engineering(ServerPlayer p,ItemStack crafted){
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses())return;
        if(!(crafted.is(Items.REPEATER)||crafted.is(Items.COMPARATOR)||crafted.is(Items.REDSTONE_TORCH)))return;
        if(crafted.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)||crafted.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME))return;
        try{
            int chance=AdvancedSkills.engineeringChance(ProfileLifecycle.profile(p).get(Profession.ENGINEER).ranks());
            if(p.getRandom().nextInt(100)<chance)give(p,new ItemStack(crafted.getItem()));
        }catch(IOException ignored){}
    }
    private static void give(ServerPlayer p,ItemStack item){
        Component name=item.getHoverName();
        p.getInventory().add(item);
        if(!item.isEmpty())p.drop(item,false);
        p.getInventory().setChanged();
        p.sendSystemMessage(Component.literal("EMERXLD — Bonus : ").append(name));
    }
    private static void survey(PlayerInteractEvent.RightClickBlock e){
        if(e.isCanceled()||e.getHand()!=InteractionHand.MAIN_HAND||!e.getEntity().isShiftKeyDown())return;
        if(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof fr.selii0z.emerxld.workshop.WorkshopBlock)return;
        var definition=ProfessionalTools.definition(e.getItemStack());
        if(definition==null||definition.profession()!=Profession.ARCHITECT)return;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer p)||!ProfessionEvents.eligible(p))return;
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses()){tell(p,"Compétence désactivée sur ce serveur.");return;}
        try{
            var progress=ProfileLifecycle.profile(p).get(Profession.ARCHITECT);
            int range=AdvancedSkills.surveyRange(progress.ranks());
            if(range==0||progress.level()<definition.tier().level()){tell(p,"Compétence Mesure et niveau de l'outil requis.");return;}
            ServerLevel level=p.serverLevel();
            BlockPos pos=e.getPos().immutable();
            if(!level.hasChunkAt(pos)||!level.getWorldBorder().isWithinBounds(pos))return;
            long now=level.getGameTime();
            Point first=POINTS.remove(p);
            if(first==null||first.level()!=level||first.expires()<now){
                POINTS.put(p,new Point(level,pos,now+6000));
                tell(p,"Point A : "+pos.toShortString()+". Sélectionne le point B.");return;
            }
            long dx=(long)pos.getX()-first.pos().getX(),dy=(long)pos.getY()-first.pos().getY(),dz=(long)pos.getZ()-first.pos().getZ();
            double distance=Math.sqrt((double)dx*dx+(double)dy*dy+(double)dz*dz);
            if(distance>range){tell(p,"Distance hors portée ("+range+" blocs). Recommence la mesure.");return;}
            tell(p,String.format(Locale.ROOT,"A → B : %.1f blocs | X : %+d, Y : %+d, Z : %+d",distance,dx,dy,dz));
            tell(p,"Dimensions inclusives : "+(Math.abs(dx)+1)+" × "+(Math.abs(dy)+1)+" × "+(Math.abs(dz)+1)+" blocs.");
        }catch(IOException ex){tell(p,"Profil indisponible.");}
    }
    private static void tell(ServerPlayer p,String text){p.sendSystemMessage(Component.literal("EMERXLD — "+text));}
}
