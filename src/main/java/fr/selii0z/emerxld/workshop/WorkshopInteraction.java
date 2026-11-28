package fr.selii0z.emerxld.workshop;

import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

final class WorkshopInteraction {
    private WorkshopInteraction(){}
    static void interact(PlayerInteractEvent.RightClickBlock e){
        if(e.isCanceled()||e.getHand()!=InteractionHand.MAIN_HAND||
            !(e.getLevel().getBlockState(e.getPos()).getBlock() instanceof WorkshopBlock workshop))return;
        ItemStack held=e.getItemStack();
        if(GemRefining.interact(e,workshop))return;
        if(RepairService.interact(e,workshop))return;
        if(!held.isEmpty()&&!(held.getItem() instanceof ProfessionalItem)&&ProfessionalTools.definition(held)==null)return;
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer player)||player instanceof FakePlayer||player.isSpectator())return;
        if(!player.isShiftKeyDown()){
            WorkshopNetwork.open(player,e.getPos(),workshop.profession());
            return;
        }
        execute(player,workshop.profession());
    }
    static void execute(ServerPlayer player,fr.selii0z.emerxld.progression.Profession profession){
        if(player instanceof FakePlayer||player.isSpectator()||player.isCreative())return;
        ItemStack held=player.getMainHandItem();
        int next=0;
        var tool=ProfessionalTools.definition(held);
        if(held.getItem() instanceof ProfessionalItem gear){
            if(gear.profession()!=profession){message(player,"emerxld.workshop.wrong");return;}
            if(ProfessionalTools.matchesConversion(profession,player.getOffhandItem())){
                ProfessionalTools.convert(player,gear,held,true);
                return;
            }
            next=gear.tier().ordinal()+1;
        }else if(tool!=null){
            if(tool.profession()!=profession){message(player,"emerxld.workshop.wrong");return;}
            next=tool.tier().ordinal()+1;
        }else if(!held.isEmpty()){
            message(player,"emerxld.workshop.wrong");return;
        }
        if(next>=EquipmentTier.values().length){message(player,"emerxld.workshop.maximum");return;}
        EquipmentTier target=EquipmentTier.values()[next];
        List<WorkshopRecipes.Cost> costs=WorkshopRecipes.costs(profession,target);
        fr.selii0z.emerxld.progression.ProfessionProgress progress;
        try{progress=ProfileLifecycle.profile(player).get(profession);}
        catch(IOException ex){message(player,"emerxld.workshop.unavailable");return;}
        ItemStack result=tool==null?ProfessionalEquipment.stack(profession,target):ProfessionalTools.stack(profession,target);
        if(tool!=null&&(held.isEnchanted()||held.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME))){
            player.sendSystemMessage(Component.translatable("emerxld.tools.upgrade_protected"));return;
        }
        if(progress.level()<target.level()){message(player,"emerxld.workshop.level",target.level());return;}
        Inventory inv=player.getInventory();
        for(var cost:costs){
            int count=0;
            for(int i=0;i<36;i++){ItemStack s=inv.getItem(i);if(s.is(cost.item()))count+=s.getCount();}
            if(count<cost.count()){message(player,"emerxld.workshop.missing",new ItemStack(cost.item()).getHoverName(),cost.count());return;}
        }
        // Allocate identity and quality only after all eligibility and cost checks.
        fr.selii0z.emerxld.quality.CraftSignature.stamp(result,held,player,profession,progress);
        int saving=fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).skillBonuses()?fr.selii0z.emerxld.progression.SkillBonuses.savingChance(profession,progress.ranks()):0;
        boolean saved=false;
        for(var cost:costs){
            int left=cost.count();
            if(!saved&&left>1&&player.getRandom().nextInt(100)<saving){left--;saved=true;}
            for(int i=0;i<36&&left>0;i++){
                ItemStack s=inv.getItem(i);
                if(s.is(cost.item())){int used=Math.min(left,s.getCount());s.shrink(used);left-=used;}
            }
        }
        // Replace the previous tier in-place, or place the initial gear in the empty main hand.
        player.setItemInHand(InteractionHand.MAIN_HAND,result);
        inv.setChanged();
        if(!player.isCreative()){
            progress.discover(38+target.ordinal());
            progress.discover(43+fr.selii0z.emerxld.quality.CraftSignature.quality(result).ordinal());
        }
        message(player,"emerxld.workshop.success",result.getHoverName());
        if(saved)player.sendSystemMessage(Component.literal("EMERXLD — Économie : une ressource préservée !"));
        message(player,"emerxld.quality.result",Component.translatable(fr.selii0z.emerxld.quality.CraftSignature.quality(result).translationKey()));
    }
    private static void message(ServerPlayer player,String key,Object... values){
        player.sendSystemMessage(Component.translatable(key,values));
    }
}
