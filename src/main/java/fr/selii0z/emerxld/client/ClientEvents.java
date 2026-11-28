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
    private static final KeyMapping OPEN = new KeyMapping("key.emerxld.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.emerxld");
    @EventBusSubscriber(modid="emerxld", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) { event.register(OPEN); }
    }
    @EventBusSubscriber(modid="emerxld", value=Dist.CLIENT, bus=EventBusSubscriber.Bus.GAME)
    public static final class GameEvents {
        @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
            while (OPEN.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null && mc.screen == null) mc.setScreen(new ProfessionScreen());
            }
        }
    }
}
