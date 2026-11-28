package fr.selii0z.emerxld.client;

import fr.selii0z.emerxld.network.ProfileNetwork;
import net.minecraft.client.Minecraft;

public final class ClientProfile {
    private ClientProfile() {}
    public static void receive(ProfileNetwork.Snapshot data) {
        if (Minecraft.getInstance().screen instanceof ProfessionScreen screen) screen.accept(data);
    }
}
