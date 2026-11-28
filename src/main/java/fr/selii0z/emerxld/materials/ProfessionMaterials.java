package fr.selii0z.emerxld.materials;
import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;
import java.util.EnumMap;

public final class ProfessionMaterials {
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("emerxld");
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"emerxld");
    private static final EnumMap<Profession,EnumMap<MaterialTier,DeferredItem<Item>>> MATERIALS=new EnumMap<>(Profession.class);
    static {
        for(Profession p:Profession.values()){
            var map=new EnumMap<MaterialTier,DeferredItem<Item>>(MaterialTier.class);
            for(MaterialTier t:MaterialTier.values()){
                map.put(t,ITEMS.register(p.id()+"_material_"+t.id(),()->new Item(new Item.Properties().rarity(
                    switch(t){case RARE -> Rarity.UNCOMMON;case EPIC -> Rarity.RARE;case MYTHIC -> Rarity.EPIC;}))));
            }
            MATERIALS.put(p,map);
        }
        TABS.register("materials",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.emerxld.materials"))
            .icon(()->stack(Profession.MINER,MaterialTier.MYTHIC))
            .displayItems((params,output)->{
                for(Profession p:Profession.values())for(MaterialTier t:MaterialTier.values())output.accept(stack(p,t));
            }).build());
    }
    private ProfessionMaterials(){}
    public static void register(IEventBus bus){ITEMS.register(bus);TABS.register(bus);}
    public static ItemStack stack(Profession p,MaterialTier t){return new ItemStack(MATERIALS.get(p).get(t).get());}
}
