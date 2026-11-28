package fr.selii0z.emerxld.storage;

import com.mojang.logging.LogUtils;
import fr.selii0z.emerxld.progression.PlayerProfessions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import java.io.IOException;
import java.util.*;

public final class ProfileLifecycle {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<MinecraftServer, ProfileStore> STORES = new IdentityHashMap<>();
    private static final Map<MinecraftServer, Integer> TICKS = new IdentityHashMap<>();
    private ProfileLifecycle() {}
    public static void register() {
        NeoForge.EVENT_BUS.addListener(ProfileLifecycle::start);
        NeoForge.EVENT_BUS.addListener(ProfileLifecycle::stop);
        NeoForge.EVENT_BUS.addListener(ProfileLifecycle::login);
        NeoForge.EVENT_BUS.addListener(ProfileLifecycle::logout);
        NeoForge.EVENT_BUS.addListener(ProfileLifecycle::tick);
    }
    private static void start(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        STORES.put(server, new ProfileStore(server.getWorldPath(LevelResource.ROOT).resolve("emerxld").resolve("profiles")));
        TICKS.put(server, 0);
        fr.selii0z.emerxld.server.ServerOptions.load(server);
    }
    public static PlayerProfessions profile(ServerPlayer player) throws IOException {
        ProfileStore store = STORES.get(player.getServer());
        if (store == null) throw new IOException("EMERXLD profile store unavailable");
        return store.get(player.getUUID());
    }
    public static void saveNow(ServerPlayer player) throws IOException {
        ProfileStore store=STORES.get(player.getServer());
        if(store==null)throw new IOException("EMERXLD profile store unavailable");
        store.save(player.getUUID());
    }
    private static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            try { fr.selii0z.emerxld.ranking.LeaderboardData.get(player.getServer()).record(player,profile(player)); }
            catch (IOException e) { LOGGER.error("Cannot load EMERXLD profile for {}", player.getUUID(), e); }
        }
    }
    private static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ProfileStore store = STORES.get(player.getServer());
            if (store != null) try { fr.selii0z.emerxld.ranking.LeaderboardData.get(player.getServer()).record(player,profile(player)); store.unload(player.getUUID()); }
            catch (IOException e) { LOGGER.error("Cannot save EMERXLD profile for {}", player.getUUID(), e); }
        }
    }
    private static void tick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        ProfileStore store = STORES.get(server);
        if (store == null) return;
        int ticks = TICKS.getOrDefault(server, 0) + 1;
        if(ticks%200==0)refreshRanks(server);
        if (ticks >= 600) {
            flush(store);
            ticks = 0;
        }
        TICKS.put(server, ticks);
    }
    private static void stop(ServerStoppingEvent event) {
        refreshRanks(event.getServer());
        fr.selii0z.emerxld.server.ServerOptions.clear(event.getServer());
        ProfileStore store = STORES.remove(event.getServer());
        TICKS.remove(event.getServer());
        if (store != null) flush(store);
    }
    public static void refreshRanks(MinecraftServer server){
        for(ServerPlayer player:server.getPlayerList().getPlayers())try{
            fr.selii0z.emerxld.ranking.LeaderboardData.get(server).record(player,profile(player));
        }catch(IOException e){LOGGER.warn("Cannot refresh ranking for {}",player.getUUID(),e);}
    }
    public static void wipeProfile(ServerPlayer player)throws IOException{
        ProfileStore store=STORES.get(player.getServer());
        if(store==null)throw new IOException("Profile store unavailable");
        store.wipe(player.getUUID());
        fr.selii0z.emerxld.ranking.LeaderboardData.get(player.getServer()).record(player,profile(player));
    }
    private static void flush(ProfileStore store) {
        try { store.saveAll(); }
        catch (IOException e) { LOGGER.error("EMERXLD profile save failed", e); }
    }
}
