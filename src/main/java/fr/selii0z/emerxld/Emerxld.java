package fr.selii0z.emerxld;

import net.neoforged.fml.common.Mod;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.gameplay.ProfessionEvents;

@Mod(Emerxld.MOD_ID)
public final class Emerxld {
    public static final String MOD_ID = "emerxld";
    public Emerxld() {
        ProfileLifecycle.register();
        ProfessionEvents.register();
    }
}
