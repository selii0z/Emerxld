package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.progression.Profession;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.*;

/** Provisional token bucket for high-throughput XP, no daily cap. Server thread only. */
final class ExperienceLimiter {
    private static final Map<MinecraftServer, Map<UUID, EnumMap<Profession, Bucket>>> SERVERS = new IdentityHashMap<>();
    private static final class Bucket {
        double remaining;
        long tick;
        Bucket(long tick, double capacity) { this.tick = tick; remaining = capacity; }
    }
    private static double rate(Profession p) {
        return switch (p) {
            case HUNTER -> 30.0;
            case ARCHITECT -> 15.0;
            case BLACKSMITH, ARMORER, JEWELER, ENGINEER, COOK, ALCHEMIST, ENCHANTER -> 50.0;
            default -> 100.0;
        };
    }
    static long allow(ServerPlayer p, Profession profession, long requested) {
        MinecraftServer server = p.getServer();
        if (server == null || requested <= 0) return 0;
        long now = server.overworld().getGameTime();
        double perSecond = rate(profession);
        double capacity = perSecond * 30;
        var profiles = SERVERS.computeIfAbsent(server, ignored -> new HashMap<>());
        var buckets = profiles.computeIfAbsent(p.getUUID(), ignored -> new EnumMap<>(Profession.class));
        Bucket bucket = buckets.computeIfAbsent(profession, ignored -> new Bucket(now, capacity));
        bucket.remaining = Math.min(capacity, bucket.remaining + Math.max(0, now - bucket.tick) * perSecond / 20);
        bucket.tick = now;
        long granted = Math.min(requested, (long) bucket.remaining);
        bucket.remaining -= granted;
        return granted;
    }
    // Retain bucket on logout to avoid resetting the burst allowance by reconnecting.
    static void remove(ServerPlayer p) {}
    static void clear(MinecraftServer server) { SERVERS.remove(server); }
}
