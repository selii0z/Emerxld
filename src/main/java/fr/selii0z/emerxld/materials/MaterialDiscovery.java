package fr.selii0z.emerxld.materials;
import fr.selii0z.emerxld.progression.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class MaterialDiscovery {
    private MaterialDiscovery(){}
    public static void tryDiscover(ServerPlayer player,Profession p,ProfessionProgress progress,long rawAccepted){
        if(rawAccepted<=0||progress.level()<75)return;
        var settings=fr.selii0z.emerxld.server.ServerOptions.get(player.getServer());
        int[] ranks=progress.ranks();
        // Highest rarity first, at most one resource from an accepted action.
        for(int i=MaterialTier.values().length-1;i>=0;i--){
            MaterialTier tier=MaterialTier.values()[i];
            double chance=DiscoveryChance.chance(tier,progress.level(),0,rawAccepted)*(settings.skillBonuses()?SkillBonuses.discoveryMultiplier(p,tier,ranks):1);
            if(settings.gearBonuses())chance*=fr.selii0z.emerxld.equipment.SpecialtyEffects.discoveryMultiplier(
                p,tier,fr.selii0z.emerxld.equipment.ProfessionalTools.activeTier(player,p,progress));
            chance=Math.min(1,chance*settings.materialMultiplier(tier));
            if(chance<=0||player.getRandom().nextDouble()>=chance)continue;
            ItemStack reward=ProfessionMaterials.stack(p,tier);
            Component name=reward.getHoverName();
            progress.discover(35+tier.ordinal());
            player.getInventory().add(reward);
            if(!reward.isEmpty())player.drop(reward,false);
            if(tier!=MaterialTier.RARE)
                player.sendSystemMessage(Component.translatable("emerxld.material.discovery",name));
            return;
        }
    }
}
