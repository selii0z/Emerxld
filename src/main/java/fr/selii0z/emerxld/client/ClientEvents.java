package fr.selii0z.emerxld.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

public final class ClientEvents {
    private static KeyMapping open;
    private static int smokeTicks;
    private static boolean smokeDone;
    @EventBusSubscriber(modid="emerxld", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) {
            open=new KeyMapping("key.emerxld.open",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_J,"key.categories.emerxld");
            event.register(open);
            com.mojang.logging.LogUtils.getLogger().info("EMERXLD key registered");
        }
    }
    @EventBusSubscriber(modid="emerxld", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.GAME)
    public static final class GameEvents {
        @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
            Minecraft mc=Minecraft.getInstance();
            if(Boolean.getBoolean("emerxld.smokeTest")&&!smokeDone){
                if(mc.getOverlay()==null&&mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen){
                    if(++smokeTicks>=40){
                        smokeDone=true;
                        com.mojang.logging.LogUtils.getLogger().info("EMERXLD_CLIENT_SMOKE_OK");
                        mc.stop();
                        return;
                    }
                }else smokeTicks=0;
            }
            if(open==null||mc.getOverlay()!=null||mc.player==null||mc.getConnection()==null)return;
            while(open.consumeClick()){
                if(mc.screen==null)mc.setScreen(new ProfessionScreen());
            }
        }
    }
}
