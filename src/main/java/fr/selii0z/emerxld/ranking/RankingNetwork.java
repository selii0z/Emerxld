package fr.selii0z.emerxld.ranking;
import fr.selii0z.emerxld.progression.Profession;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import fr.selii0z.emerxld.network.ProfileNetwork;
import fr.selii0z.emerxld.server.ServerOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.common.util.FakePlayer;
import java.util.*;
import java.io.IOException;

public final class RankingNetwork{
    private static final Map<ServerPlayer,Long> LAST=new WeakHashMap<>(),WIPES=new WeakHashMap<>();
    private RankingNetwork(){}
    public record Request(int profession) implements CustomPacketPayload{
        public static final Type<Request> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","ranking_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Request> CODEC=StreamCodec.of((buf,r)->buf.writeVarInt(r.profession),buf->new Request(buf.readVarInt()));
        @Override public Type<Request> type(){return TYPE;}
    }
    public record Row(String name,int level,long xp){}
    public record Result(int profession,int total,int ownRank,List<Row> entries) implements CustomPacketPayload{
        public Result{entries=List.copyOf(entries);if(entries.size()>10)throw new IllegalArgumentException("rows");}
        public static final Type<Result> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","ranking_result"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Result> CODEC=StreamCodec.of((buf,r)->{
            buf.writeVarInt(r.profession);buf.writeVarInt(r.total);buf.writeVarInt(r.ownRank);buf.writeVarInt(r.entries.size());
            for(Row row:r.entries){buf.writeUtf(row.name,64);buf.writeVarInt(row.level);buf.writeVarLong(row.xp);}
        },buf->{
            int p=buf.readVarInt(),total=buf.readVarInt(),own=buf.readVarInt(),n=buf.readVarInt();
            if(n<0||n>10)throw new IllegalArgumentException("ranking size");
            List<Row> rows=new ArrayList<>();
            for(int i=0;i<n;i++)rows.add(new Row(buf.readUtf(64),buf.readVarInt(),buf.readVarLong()));
            return new Result(p,total,own,rows);
        });
        @Override public Type<Result> type(){return TYPE;}
    }
    public record Wipe() implements CustomPacketPayload{
        public static final Type<Wipe> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","profile_wipe"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Wipe> CODEC=StreamCodec.unit(new Wipe());
        @Override public Type<Wipe> type(){return TYPE;}
    }
    public static void register(PayloadRegistrar registrar){
        registrar.playToServer(Request.TYPE,Request.CODEC,(r,ctx)->{
            if(!(ctx.player() instanceof ServerPlayer p)||r.profession<-1||r.profession>=Profession.values().length)return;
            long now=p.serverLevel().getGameTime();
            Long last=LAST.get(p);if(last!=null&&now>=last&&now-last<10)return;LAST.put(p,now);
            var data=LeaderboardData.get(p.getServer());
            try{data.record(p,ProfileLifecycle.profile(p));}catch(IOException ignored){}
            PacketDistributor.sendToPlayer(p,data.rank(p.getUUID(),r.profession));
        });
        registrar.playToServer(Wipe.TYPE,Wipe.CODEC,(r,ctx)->{
            if(!(ctx.player() instanceof ServerPlayer p)||p instanceof FakePlayer||p.isSpectator()||!ServerOptions.wipeAllowed(p.getServer()))return;
            long now=p.serverLevel().getGameTime();Long last=WIPES.get(p);
            if(last!=null&&now>=last&&now-last<100)return;WIPES.put(p,now);
            try{ProfileLifecycle.wipeProfile(p);p.sendSystemMessage(Component.literal("EMERXLD — Profil réinitialisé."));}
            catch(IOException ex){p.sendSystemMessage(Component.literal("EMERXLD — Échec de sauvegarde : wipe annulé."));}
            ProfileNetwork.send(p);
        });
        registrar.playToClient(Result.TYPE,Result.CODEC,(r,ctx)->fr.selii0z.emerxld.client.RankingClient.receive(r));
    }
}
