package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.equipment.ProfessionalEquipment;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import java.io.IOException;
import java.util.List;

public final class SkillEffects {
    private SkillEffects(){}
    /** Half a percent XP per allocated point; total <= 20% at 200. */
    public static int skillBonusBasisPoints(int spent){return Math.clamp(spent,0,40)*50;}
    public static long enhanceXp(ServerPlayer player,Profession p,ProfessionProgress progress,long raw){
        int basis=skillBonusBasisPoints(progress.spentPoints())+SkillBonuses.xpBasisPoints(p,progress.ranks())+ProfessionalEquipment.activeXpPercent(player,p,progress)*100;
        long safe=Math.min(raw,Long.MAX_VALUE/30000);
        long scaled=safe*(10000L+basis);
        long result=scaled/10000;
        if(player.getRandom().nextInt(10000)<scaled%10000)result++;
        return result;
    }
    /** Fisher's Appât skill: 5% per rank to add one fish, never duplicate treasure. */
    public static void fishingBonus(ServerPlayer player,List<ItemStack> drops){
        try{
            int chance=SkillBonuses.fishChance(Profession.FISHER,ProfileLifecycle.profile(player).get(Profession.FISHER).ranks());
            int toolBonus=fr.selii0z.emerxld.equipment.ProfessionalTools.activeFishingBonus(player);
            if(player.getRandom().nextInt(100)>=chance+toolBonus)return;
            for(ItemStack stack:drops){
                if(stack.is(ItemTags.FISHES)&&stack.getCount()<stack.getMaxStackSize()){stack.grow(1);return;}
            }
        }catch(IOException ignored){}
    }
}
