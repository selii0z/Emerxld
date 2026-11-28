package fr.selii0z.emerxld.network;

import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.client.ClientProfile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.io.IOException;
import java.util.*;

public final class ProfileNetwork {
    private static final Map<ServerPlayer, Long> LAST = new WeakHashMap<>();
    private ProfileNetwork() {}
    public record Request() implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","profile_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.unit(new Request());
        @Override public Type<Request> type() { return TYPE; }
    }
    public record Snapshot(boolean available, long[] xp) implements CustomPacketPayload {
        public static final Type<Snapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","profile_snapshot"));
        public Snapshot { xp = xp.clone(); if (xp.length != Profession.values().length) throw new IllegalArgumentException("Invalid profile size"); }
        @Override public long[] xp() { return xp.clone(); }
        public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = StreamCodec.of(
            (buf, data) -> { buf.writeBoolean(data.available); for (long value : data.xp) buf.writeVarLong(value); },
            buf -> { boolean ok = buf.readBoolean(); long[] values = new long[Profession.values().length];
                for(int i=0;i<values.length;i++) values[i] = Math.clamp(buf.readVarLong(), 0L, LevelCurve.maxXp());
                return new Snapshot(ok, values); });
        @Override public Type<Snapshot> type() { return TYPE; }
    }
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(Request.TYPE, Request.CODEC, (data, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            long now = player.serverLevel().getGameTime();
            Long last = LAST.get(player);
            if (last != null && now >= last && now - last < 10) return;
            LAST.put(player, now);
            long[] xp = new long[Profession.values().length];
            boolean ok = true;
            try {
                PlayerProfessions profile = ProfileLifecycle.profile(player);
                for (Profession p : Profession.values()) xp[p.ordinal()] = profile.get(p).xp();
            } catch (IOException e) { ok = false; }
            PacketDistributor.sendToPlayer(player, new Snapshot(ok, xp));
        });
        registrar.playToClient(Snapshot.TYPE, Snapshot.CODEC, (data, context) -> ClientProfile.receive(data));
    }
}
