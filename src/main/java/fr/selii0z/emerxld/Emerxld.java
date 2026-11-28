package fr.selii0z.emerxld;

import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.gameplay.ProfessionEvents;
import fr.selii0z.emerxld.network.ProfileNetwork;
import fr.selii0z.emerxld.equipment.ProfessionalEquipment;

@Mod(Emerxld.MOD_ID)
public final class Emerxld {
    public static final String MOD_ID = "emerxld";
    private static final org.slf4j.Logger LOGGER=com.mojang.logging.LogUtils.getLogger();
    public Emerxld(IEventBus modBus) {
        stage("equipment",()->ProfessionalEquipment.register(modBus));
        stage("tools",()->fr.selii0z.emerxld.equipment.ProfessionalTools.register(modBus));
        stage("materials",()->fr.selii0z.emerxld.materials.ProfessionMaterials.register(modBus));
        stage("workshops",()->fr.selii0z.emerxld.workshop.Workshops.register(modBus));
        stage("profile lifecycle",ProfileLifecycle::register);
        stage("gameplay events",ProfessionEvents::register);
        stage("network",()->modBus.addListener(ProfileNetwork::register));
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event)->LOGGER.info("EMERXLD common setup reached"));
        LOGGER.info("EMERXLD constructor complete");
    }
    private static void stage(String name,Runnable action){
        LOGGER.info("EMERXLD initializing {}",name);
        try{action.run();}catch(RuntimeException|LinkageError failure){
            LOGGER.error("EMERXLD initialization failed at {}",name,failure);
            throw failure;
        }
    }
}
