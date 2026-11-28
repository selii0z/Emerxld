package fr.selii0z.emerxld.workshop;

import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.*;
import java.util.EnumMap;

public final class Workshops {
    private static final DeferredRegister.Blocks BLOCKS=DeferredRegister.createBlocks("emerxld");
    private static final DeferredRegister.Items ITEMS=DeferredRegister.createItems("emerxld");
    private static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,"emerxld");
    private static final EnumMap<Profession,DeferredBlock<WorkshopBlock>> WORKSHOPS=new EnumMap<>(Profession.class);
    private static final EnumMap<Profession,DeferredItem<BlockItem>> WORKSHOP_ITEMS=new EnumMap<>(Profession.class);
    static {
        for(Profession p:Profession.values()){
            String id=p.id()+"_workshop";
            var block=BLOCKS.register(id,()->new WorkshopBlock(p,BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD)));
            WORKSHOPS.put(p,block);
            WORKSHOP_ITEMS.put(p,ITEMS.register(id,()->new BlockItem(block.get(),new Item.Properties())));
        }
        TABS.register("workshops",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.emerxld.workshops"))
            .icon(()->new ItemStack(WORKSHOP_ITEMS.get(Profession.BLACKSMITH).get()))
            .displayItems((params,output)->{for(Profession p:Profession.values())output.accept(WORKSHOP_ITEMS.get(p).get());}).build());
    }
    private Workshops(){}
    public static void register(IEventBus bus){
        BLOCKS.register(bus);ITEMS.register(bus);TABS.register(bus);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,WorkshopInteraction::interact);
    }
}
