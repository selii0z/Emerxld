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
    public Emerxld(IEventBus modBus) {
        ProfessionalEquipment.register(modBus);
        fr.selii0z.emerxld.equipment.ProfessionalTools.register(modBus);
        fr.selii0z.emerxld.materials.ProfessionMaterials.register(modBus);
        fr.selii0z.emerxld.workshop.Workshops.register(modBus);
        ProfileLifecycle.register();
        ProfessionEvents.register();
        modBus.addListener(ProfileNetwork::register);
    }
}
