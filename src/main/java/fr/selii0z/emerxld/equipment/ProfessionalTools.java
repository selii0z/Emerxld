package fr.selii0z.emerxld.equipment;

import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.quality.CraftSignature;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.*;
import java.util.*;
import java.io.IOException;

public final class ProfessionalTools {
    public record Definition(Profession profession,EquipmentTier tier){}
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("emerxld");
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"emerxld");
    private static final Map<Definition,DeferredItem<Item>> TOOLS=new LinkedHashMap<>();
    private static final Set<Profession> SUPPORTED=EnumSet.allOf(Profession.class);
    static {
        for(Profession p:Profession.values())if(SUPPORTED.contains(p))for(EquipmentTier t:EquipmentTier.values()){
            Definition d=new Definition(p,t);
            TOOLS.put(d,ITEMS.register(p.id()+"_tool_"+t.id(),()->create(d)));
        }
        TABS.register("tools",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.emerxld.tools"))
            .icon(()->stack(Profession.MINER,EquipmentTier.EMERALD))
            .displayItems((params,output)->TOOLS.values().forEach(holder->output.accept(holder.get()))).build());
    }
    private ProfessionalTools(){}
    public static void register(IEventBus bus){
        ITEMS.register(bus);TABS.register(bus);
        NeoForge.EVENT_BUS.addListener(ProfessionalTools::tooltip);
    }
    private static Item create(Definition d){
        EquipmentTier t=d.tier();
        var tier=new ProfessionalToolTier(t);
        var props=new Item.Properties().rarity(switch(t){
            case PROFESSIONAL -> Rarity.COMMON;case EXPERT -> Rarity.UNCOMMON;
            case LEGENDARY -> Rarity.RARE;case MYTHIC,EMERALD -> Rarity.EPIC;});
        if(t.ordinal()>=3)props.fireResistant();
        return switch(d.profession()){
            case MINER -> new PickaxeItem(tier,props.attributes(PickaxeItem.createAttributes(tier,1,-2.8f)));
            case LUMBERJACK -> new AxeItem(tier,props.attributes(AxeItem.createAttributes(tier,5,-3f)));
            case FARMER -> new HoeItem(tier,props.attributes(HoeItem.createAttributes(tier,-3,0f)));
            case FISHER -> new FishingRodItem(props.durability(ToolStats.smallDurability(t)));
            case HERBALIST -> new ShearsItem(props.durability(ToolStats.smallDurability(t)));
            case HUNTER -> new BowItem(props.durability(ToolStats.durability(t)));
            case ARMORER -> new ShieldItem(props.durability(ToolStats.durability(t)));
            case BREEDER,BLACKSMITH,ALCHEMIST,COOK,JEWELER,ENCHANTER,ENGINEER,ARCHITECT -> new Item(props.stacksTo(1));
        };
    }
    public static ItemStack stack(Profession p,EquipmentTier tier){
        var holder=TOOLS.get(new Definition(p,tier));return holder==null?ItemStack.EMPTY:new ItemStack(holder.get());
    }
    public static Definition definition(ItemStack s){
        if(s.isEmpty())return null;
        for(var e:TOOLS.entrySet())if(e.getValue().isBound()&&s.is(e.getValue().get()))return e.getKey();
        return null;
    }
    public static boolean matchesConversion(Profession p,ItemStack base){
        if(base.isEmpty()||base.getCount()!=1||base.isDamaged()||base.isEnchanted()||base.has(DataComponents.CUSTOM_NAME)||base.has(DataComponents.CUSTOM_DATA))return false;
        return switch(p){
            case MINER -> base.is(Items.DIAMOND_PICKAXE);
            case LUMBERJACK -> base.is(Items.DIAMOND_AXE);
            case FARMER -> base.is(Items.DIAMOND_HOE);
            case FISHER -> base.is(Items.FISHING_ROD);
            case HERBALIST -> base.is(Items.SHEARS);
            case HUNTER -> base.is(Items.BOW);
            case BREEDER -> base.is(Items.GOLDEN_CARROT);
            case BLACKSMITH -> base.is(Items.ANVIL);
            case ARMORER -> base.is(Items.SHIELD);
            case ALCHEMIST -> base.is(Items.BREWING_STAND);
            case COOK -> base.is(Items.CAULDRON);
            case JEWELER -> base.is(Items.SPYGLASS);
            case ENCHANTER -> base.is(Items.BOOK);
            case ENGINEER -> base.is(Items.COMPARATOR);
            case ARCHITECT -> base.is(Items.COMPASS);
        };
    }
    public static void convert(ServerPlayer player,ProfessionalItem gear,ItemStack held,boolean execute){
        if(!matchesConversion(gear.profession(),player.getOffhandItem()))return;
        if(!execute){
            player.sendSystemMessage(Component.translatable("emerxld.tools.convert_preview",stack(gear.profession(),gear.tier()).getHoverName()));
            return;
        }
        try{
            if(ProfileLifecycle.profile(player).get(gear.profession()).level()<gear.tier().level()){
                player.sendSystemMessage(Component.translatable("emerxld.workshop.level",gear.tier().level()));return;
            }
            ItemStack result=stack(gear.profession(),gear.tier());
            var signature=held.get(DataComponents.CUSTOM_DATA);
            if(signature!=null)result.set(DataComponents.CUSTOM_DATA,signature);
            player.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND,result);
            player.getInventory().setChanged();
            player.sendSystemMessage(Component.translatable("emerxld.workshop.success",result.getHoverName()));
        }catch(IOException ex){player.sendSystemMessage(Component.translatable("emerxld.workshop.unavailable"));}
    }
    public static int activeXpPercent(ServerPlayer player,Profession p,ProfessionProgress progress){
        int best=0;
        for(ItemStack held:List.of(player.getMainHandItem(),player.getOffhandItem())){
            Definition d=definition(held);
            if(d!=null&&d.profession()==p&&progress.level()>=d.tier().level())
                best=Math.max(best,d.tier().xpPercent()+CraftSignature.bonus(held));
        }
        return best;
    }
    public static int activeFishingBonus(ServerPlayer player){
        Definition d=definition(player.getMainHandItem());
        if(d==null||d.profession()!=Profession.FISHER)return 0;
        try{
            return ProfileLifecycle.profile(player).get(Profession.FISHER).level()>=d.tier().level()?ToolStats.fishChance(d.tier()):0;
        }catch(IOException ignored){return 0;}
    }
    public static EquipmentTier activeTier(ServerPlayer player,Profession p,ProfessionProgress progress){
        EquipmentTier best=null;
        for(ItemStack held:List.of(player.getMainHandItem(),player.getOffhandItem())){
            Definition d=definition(held);
            if(d!=null&&d.profession()==p&&progress.level()>=d.tier().level()
                &&(best==null||d.tier().ordinal()>best.ordinal()))best=d.tier();
        }
        return best;
    }
    private static void tooltip(ItemTooltipEvent e){
        var d=definition(e.getItemStack());
        if(d==null)return;
        var lines=e.getToolTip();
        lines.add(Component.translatable("emerxld.equipment.requirement",d.profession().label(),d.tier().level()).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("emerxld.equipment.xp",d.tier().xpPercent()).withStyle(ChatFormatting.GREEN));
        lines.add(Component.translatable("emerxld.tools.eitherhand").withStyle(ChatFormatting.GRAY));
        var effect=SpecialtyEffects.effect(d.profession());
        if(effect!=SpecialtyEffects.Effect.NONE)lines.add(Component.translatable("emerxld.tools.effect."+effect.id(),SpecialtyEffects.percent(d.tier())).withStyle(ChatFormatting.GREEN));
        if(d.profession()==Profession.FISHER)lines.add(Component.translatable("emerxld.tools.fish",ToolStats.fishChance(d.tier())).withStyle(ChatFormatting.GREEN));
        CraftSignature.appendTooltip(e.getItemStack(),lines);
    }
}
