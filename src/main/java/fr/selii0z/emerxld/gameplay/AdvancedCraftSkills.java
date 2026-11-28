package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.*;
import java.util.*;
import java.io.IOException;

final class AdvancedCraftSkills {
    private static final Map<LivingEntity,UUID> KILLS=new WeakHashMap<>();
    private static final TagKey<Item> COOKING=TagKey.create(Registries.ITEM,ResourceLocation.fromNamespaceAndPath("emerxld","cooking"));
    private AdvancedCraftSkills(){}
    static void register(){
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AdvancedCraftSkills::drops);
        NeoForge.EVENT_BUS.addListener(AdvancedCraftSkills::finish);
    }
    static void rememberKill(LivingDeathEvent e){
        if(e.getSource().getEntity() instanceof ServerPlayer p&&fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()&&fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses())KILLS.put(e.getEntity(),p.getUUID());
    }
    private static void drops(LivingDropsEvent e){
        UUID accepted=KILLS.remove(e.getEntity());
        if(e.isCanceled()||!(e.getSource().getEntity() instanceof ServerPlayer p)||
           !ProfessionEvents.eligible(p)||!p.getUUID().equals(accepted))return;
        try{
            int chance=AdvancedSkills.huntingChance(ProfileLifecycle.profile(p).get(Profession.HUNTER).ranks());
            if(p.getRandom().nextInt(100)>=chance)return;
            for(ItemEntity entity:e.getDrops()){
                ItemStack stack=entity.getItem();
                if(stack.isEmpty()||stack.has(DataComponents.CUSTOM_DATA)||stack.getCount()>=stack.getMaxStackSize()||!commonLoot(stack))continue;
                ItemStack bonus=stack.copy();bonus.grow(1);entity.setItem(bonus);return;
            }
        }catch(IOException ignored){}
    }
    private static boolean commonLoot(ItemStack s){
        return s.is(Items.BEEF)||s.is(Items.COOKED_BEEF)||s.is(Items.PORKCHOP)||s.is(Items.COOKED_PORKCHOP)||
            s.is(Items.MUTTON)||s.is(Items.COOKED_MUTTON)||s.is(Items.CHICKEN)||s.is(Items.COOKED_CHICKEN)||
            s.is(Items.RABBIT)||s.is(Items.COOKED_RABBIT)||s.is(Items.LEATHER)||s.is(Items.FEATHER)||
            s.is(Items.BONE)||s.is(Items.STRING)||s.is(Items.ROTTEN_FLESH);
    }
    private static void finish(LivingEntityUseItemEvent.Finish e){
        if(!(e.getEntity() instanceof ServerPlayer p)||!ProfessionEvents.eligible(p))return;
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses())return;
        ItemStack used=e.getItem();
        try{
            var profile=ProfileLifecycle.profile(p);
            if(used.is(COOKING)&&used.has(DataComponents.FOOD)){
                float bonus=AdvancedSkills.foodSaturation(profile.get(Profession.COOK).ranks());
                if(bonus>0){
                    var food=p.getFoodData();
                    food.setSaturation(Math.min(food.getFoodLevel(),food.getSaturationLevel()+bonus));
                }
            }
            if(!used.is(Items.POTION))return;
            int percent=AdvancedSkills.potionDurationPercent(profile.get(Profession.ALCHEMIST).ranks());
            if(percent<=0)return;
            var contents=used.get(DataComponents.POTION_CONTENTS);
            if(contents==null)return;
            Set<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> seen=new HashSet<>();
            for(MobEffectInstance original:contents.getAllEffects()){
                var type=original.getEffect();
                if(original.getDuration()<=0||type.value().isInstantenous()||
                   type.value().getCategory()!=MobEffectCategory.BENEFICIAL||!seen.add(type))continue;
                var active=p.getEffect(type);
                if(active==null||active.getAmplifier()!=original.getAmplifier()||
                   active.getDuration()<=0||active.getDuration()>original.getDuration())continue;
                int duration=AdvancedSkills.extendedDuration(original.getDuration(),percent);
                p.addEffect(new MobEffectInstance(type,duration,active.getAmplifier(),active.isAmbient(),active.isVisible(),active.showIcon()));
            }
        }catch(IOException ignored){}
    }
}
