package fr.selii0z.emerxld.workshop;

import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import java.io.IOException;

/** Explicit two-hand repair recipe. Mutates only damage, preserving all other item data. */
final class RepairService {
    private RepairService(){}
    static boolean interact(PlayerInteractEvent.RightClickBlock e,WorkshopBlock workshop){
        Profession p=workshop.profession();
        if(p!=Profession.BLACKSMITH&&p!=Profession.ARMORER)return false;
        ItemStack target=e.getItemStack(), reagent=e.getEntity().getOffhandItem();
        if(!target.isDamaged()||target.getCount()!=1||reagent.isEmpty())return false;
        Item required=ingredient(p,target);
        if(required==null||!reagent.is(required))return false;
        e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);
        if(!(e.getEntity() instanceof ServerPlayer player)||player instanceof FakePlayer||player.isCreative()||player.isSpectator())return true;
        if(!fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).skillBonuses()){
            player.sendSystemMessage(Component.literal("EMERXLD — Service désactivé sur ce serveur."));return true;
        }
        try{
            int percent=AdvancedSkills.repairPercent(p,ProfileLifecycle.profile(player).get(p).ranks());
            int amount=AdvancedSkills.repairAmount(target.getMaxDamage(),target.getDamageValue(),percent);
            if(amount==0){player.sendSystemMessage(Component.literal("EMERXLD — Compétence de réparation requise."));return true;}
            if(!player.isShiftKeyDown()){
                player.sendSystemMessage(Component.literal("EMERXLD — Réparer "+amount+" points de durabilité contre 1 matériau : accroupis-toi et fais clic droit."));
                return true;
            }
            reagent.shrink(1);target.setDamageValue(target.getDamageValue()-amount);player.getInventory().setChanged();
            player.sendSystemMessage(Component.literal("EMERXLD — Réparation : +"+amount+" durabilité."));
        }catch(IOException ex){player.sendSystemMessage(Component.translatable("emerxld.workshop.unavailable"));}
        return true;
    }
    private static Item ingredient(Profession p,ItemStack target){
        var d=ProfessionalTools.definition(target);
        if(d!=null){
            if(p==Profession.ARMORER&&d.profession()==Profession.ARMORER)return Items.IRON_INGOT;
            if(p==Profession.BLACKSMITH&&(d.profession()==Profession.MINER||d.profession()==Profession.LUMBERJACK||d.profession()==Profession.FARMER))
                return d.tier().ordinal()>=3?Items.NETHERITE_INGOT:Items.DIAMOND;
            return null;
        }
        if(p==Profession.BLACKSMITH&&(target.is(Items.IRON_PICKAXE)||target.is(Items.IRON_AXE)||target.is(Items.IRON_HOE)||
             target.is(Items.IRON_SHOVEL)||target.is(Items.IRON_SWORD)))return Items.IRON_INGOT;
        if(p==Profession.ARMORER&&(target.is(Items.IRON_HELMET)||target.is(Items.IRON_CHESTPLATE)||
             target.is(Items.IRON_LEGGINGS)||target.is(Items.IRON_BOOTS)||target.is(Items.SHIELD)))return Items.IRON_INGOT;
        return null;
    }
}
