package fr.selii0z.emerxld.quality;
import fr.selii0z.emerxld.progression.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import java.util.*;

public final class CraftSignature {
    private static final String KEY="emerxld_creation";
    private CraftSignature(){}
    private static CompoundTag read(ItemStack stack){
        CustomData data=stack.get(DataComponents.CUSTOM_DATA);
        return data==null?new CompoundTag():data.copyTag().getCompound(KEY);
    }
    public static CraftQuality quality(ItemStack stack){return CraftQuality.parse(read(stack).getString("quality"));}
    public static int bonus(ItemStack stack){
        CompoundTag tag=read(stack);
        return Math.clamp(tag.getInt("bonus"),0,quality(stack).maxBonus());
    }
    public static int effectivePoints(ServerPlayer player,Profession profession,ProfessionProgress progress){
        var settings=fr.selii0z.emerxld.server.ServerOptions.get(player.getServer());
        int points=settings.skillBonuses()?SkillBonuses.qualityPoints(profession,progress.ranks()):0;
        var toolTier=fr.selii0z.emerxld.equipment.ProfessionalTools.activeTier(player,profession,progress);
        int qualityBonus=settings.gearBonuses()?fr.selii0z.emerxld.equipment.SpecialtyEffects.qualityPoints(profession,toolTier):0;
        return Math.min(20,points+qualityBonus);
    }
    public static void stamp(ItemStack result,ItemStack previous,ServerPlayer player,Profession profession,ProfessionProgress progress){
        CraftQuality quality=CraftQuality.values()[QualityRoll.roll(progress.level(),effectivePoints(player,profession,progress),player.getRandom().nextDouble())];
        int max=quality.maxBonus();
        int bonus=max==0?0:Math.max(1,max-2)+player.getRandom().nextInt(Math.min(3,max));
        // Upgrades never downgrade previous quality or bonus.
        CraftQuality old=quality(previous);
        if(old.ordinal()>quality.ordinal()){quality=old;bonus=bonus(previous);}
        else if(old==quality)bonus=Math.max(bonus,bonus(previous));
        CompoundTag prior=read(previous), tag=new CompoundTag();
        tag.putString("quality",quality.name());
        tag.putInt("bonus",bonus);
        tag.putString("creator",prior.hasUUID("creator_id")?prior.getString("creator"):player.getGameProfile().getName());
        tag.putUUID("creator_id",prior.hasUUID("creator_id")?prior.getUUID("creator_id"):player.getUUID());
        tag.putInt("creator_level",prior.hasUUID("creator_id")?prior.getInt("creator_level"):progress.level());
        tag.putString("last_artisan",player.getGameProfile().getName());
        tag.putUUID("last_artisan_id",player.getUUID());
        tag.putInt("last_level",progress.level());
        tag.putString("profession",profession.id());
        tag.putUUID("identity",prior.hasUUID("identity")?prior.getUUID("identity"):UUID.randomUUID());
        if(prior.getLong("serial")>0)tag.putLong("serial",prior.getLong("serial"));
        else if(quality.ordinal()>=CraftQuality.LEGENDARY.ordinal())tag.putLong("serial",CreationSequence.get(player.serverLevel()).allocate());
        CustomData.update(DataComponents.CUSTOM_DATA,result,nbt->nbt.put(KEY,tag));
    }
    public static void appendTooltip(ItemStack stack,List<Component> lines){
        CompoundTag tag=read(stack);
        if(!tag.hasUUID("identity"))return;
        CraftQuality quality=quality(stack);
        lines.add(Component.translatable(quality.translationKey()).withStyle(quality.color(),ChatFormatting.BOLD));
        if(bonus(stack)>0)lines.add(Component.translatable("emerxld.quality.bonus",bonus(stack)).withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable("emerxld.quality.creator",tag.getString("creator"),tag.getInt("creator_level")).withStyle(ChatFormatting.GOLD));
        if(!tag.getString("creator").equals(tag.getString("last_artisan")))
            lines.add(Component.translatable("emerxld.quality.upgrader",tag.getString("last_artisan"),tag.getInt("last_level")).withStyle(ChatFormatting.GRAY));
        long serial=tag.getLong("serial");
        if(serial>0)lines.add(Component.translatable("emerxld.quality.serial",String.format(Locale.ROOT,"%06d",serial)).withStyle(quality.color()));
    }
}
