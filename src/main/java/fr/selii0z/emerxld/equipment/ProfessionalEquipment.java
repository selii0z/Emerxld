package fr.selii0z.emerxld.equipment;

import fr.selii0z.emerxld.progression.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import java.util.EnumMap;

public final class ProfessionalEquipment {
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("emerxld");
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"emerxld");
    private static final EnumMap<Profession,EnumMap<EquipmentTier,DeferredItem<ProfessionalItem>>> GEAR=new EnumMap<>(Profession.class);
    static {
        for(Profession p:Profession.values()){
            var tiers=new EnumMap<EquipmentTier,DeferredItem<ProfessionalItem>>(EquipmentTier.class);
            for(EquipmentTier t:EquipmentTier.values()){
                String id=p.id()+"_gear_"+t.id();
                tiers.put(t,ITEMS.register(id,()->new ProfessionalItem(p,t,new Item.Properties().stacksTo(1).rarity(
                    switch(t){case PROFESSIONAL -> Rarity.COMMON;case EXPERT -> Rarity.UNCOMMON;
                        case LEGENDARY -> Rarity.RARE;case MYTHIC,EMERALD -> Rarity.EPIC;}))));
            }
            GEAR.put(p,tiers);
        }
        TABS.register("equipment",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.emerxld.equipment"))
            .icon(()->stack(Profession.MINER,EquipmentTier.EMERALD))
            .displayItems((params,output)->{
                for(Profession p:Profession.values())for(EquipmentTier t:EquipmentTier.values())output.accept(stack(p,t));
            }).build());
    }
    private ProfessionalEquipment(){}
    public static void register(IEventBus bus){ITEMS.register(bus);TABS.register(bus);}
    public static ItemStack stack(Profession p,EquipmentTier tier){return new ItemStack(GEAR.get(p).get(tier).get());}
    public static int activeXpPercent(ServerPlayer player,Profession p,ProfessionProgress progress){
        int off=0;
        if(player.getOffhandItem().getItem() instanceof ProfessionalItem item
            && item.profession()==p && progress.level()>=item.tier().level())
            off=item.tier().xpPercent()+fr.selii0z.emerxld.quality.CraftSignature.bonus(player.getOffhandItem());
        return Math.max(off,ProfessionalTools.activeXpPercent(player,p,progress));
    }
}
