package fr.selii0z.emerxld.client;
import fr.selii0z.emerxld.workshop.WorkshopNetwork;
import net.minecraft.client.Minecraft;
public final class WorkshopClient{
    private WorkshopClient(){}
    public static void receive(WorkshopNetwork.View view){
        var mc=Minecraft.getInstance();
        if(view.opening())mc.setScreen(new WorkshopScreen(view));
        else if(mc.screen instanceof WorkshopScreen screen)screen.accept(view);
    }
}
