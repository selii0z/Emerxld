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
    private static final Map<ServerPlayer, Long> LAST_MUTATION = new WeakHashMap<>();
    private ProfileNetwork() {}
    public record SkillAction(int profession,int branch,int node,boolean reset) implements CustomPacketPayload {
        public static final Type<SkillAction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","skill_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,SkillAction> CODEC=StreamCodec.of(
            (buf,d)->{buf.writeVarInt(d.profession);buf.writeVarInt(d.branch);buf.writeVarInt(d.node);buf.writeBoolean(d.reset);},
            buf->new SkillAction(buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readBoolean()));
        @Override public Type<SkillAction> type(){return TYPE;}
    }
    public record RewardAction(int profession,int milestone,boolean collection) implements CustomPacketPayload {
        public static final Type<RewardAction> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","reward_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,RewardAction> CODEC=StreamCodec.of(
            (buf,d)->{buf.writeVarInt(d.profession);buf.writeVarInt(d.milestone);buf.writeBoolean(d.collection);},
            buf->new RewardAction(buf.readVarInt(),buf.readVarInt(),buf.readBoolean()));
        @Override public Type<RewardAction> type(){return TYPE;}
    }
    public record Request() implements CustomPacketPayload {
        public static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","profile_request"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.unit(new Request());
        @Override public Type<Request> type() { return TYPE; }
    }
    public record Snapshot(boolean available, long[] xp, int[] ranks,long[] discoveries,long[] rewardMasks,int[] collectionClaims,boolean wipeAllowed) implements CustomPacketPayload {
        public static final Type<Snapshot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","profile_snapshot"));
        public Snapshot { xp = xp.clone(); if (xp.length != Profession.values().length) throw new IllegalArgumentException("Invalid profile size"); ranks=ranks.clone(); if(ranks.length!=Profession.values().length*SkillCatalog.COUNT) throw new IllegalArgumentException("Invalid rank size"); discoveries=discoveries.clone(); if(discoveries.length!=xp.length)throw new IllegalArgumentException("Invalid discoveries size"); rewardMasks=rewardMasks.clone(); collectionClaims=collectionClaims.clone(); if(rewardMasks.length!=xp.length||collectionClaims.length!=xp.length)throw new IllegalArgumentException("Invalid reward size"); }
        @Override public long[] xp() { return xp.clone(); }
        @Override public int[] ranks(){return ranks.clone();}
        @Override public long[] discoveries(){return discoveries.clone();}
        @Override public long[] rewardMasks(){return rewardMasks.clone();}
        @Override public int[] collectionClaims(){return collectionClaims.clone();}
        public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC = StreamCodec.of(
            (buf, data) -> { buf.writeBoolean(data.available); for (long value : data.xp) buf.writeVarLong(value); for(int rank:data.ranks)buf.writeByte(rank); for(long mask:data.discoveries)buf.writeVarLong(mask); for(long mask:data.rewardMasks)buf.writeVarLong(mask); for(int mask:data.collectionClaims)buf.writeByte(mask); buf.writeBoolean(data.wipeAllowed); },
            buf -> { boolean ok = buf.readBoolean(); long[] values = new long[Profession.values().length];
                for(int i=0;i<values.length;i++) values[i] = Math.clamp(buf.readVarLong(), 0L, LevelCurve.maxXp());
                int[] ranks=new int[values.length*SkillCatalog.COUNT];
                for(int i=0;i<ranks.length;i++)ranks[i]=Math.clamp(buf.readUnsignedByte(),0,SkillCatalog.MAX_RANK);
                long[] discoveries=new long[values.length]; for(int i=0;i<values.length;i++)discoveries[i]=buf.readVarLong()&((1L<<50)-1);
                long[] rewards=new long[values.length]; int[] claims=new int[values.length];
                for(int i=0;i<values.length;i++)rewards[i]=buf.readVarLong()&((1L<<RewardMilestones.levels().length)-1);
                for(int i=0;i<values.length;i++)claims[i]=buf.readUnsignedByte()&31;
                return new Snapshot(ok, values,ranks,discoveries,rewards,claims,buf.readBoolean()); });
        @Override public Type<Snapshot> type() { return TYPE; }
    }
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("6");
        registrar.playToServer(Request.TYPE, Request.CODEC, (data, context) -> {
            if (!(context.player() instanceof ServerPlayer player)) return;
            long now = player.serverLevel().getGameTime();
            Long last = LAST.get(player);
            if (last != null && now >= last && now - last < 10) return;
            LAST.put(player, now);
            send(player);
        });
        registrar.playToServer(SkillAction.TYPE,SkillAction.CODEC,(data,context)->{
            if(!(context.player() instanceof ServerPlayer player))return;
            if(data.profession<0||data.profession>=Profession.values().length)return;
            long now=player.serverLevel().getGameTime();
            Long last=LAST_MUTATION.get(player);
            if(last!=null&&now>=last&&now-last<2)return;
            LAST_MUTATION.put(player,now);
            try {
                ProfessionProgress p=ProfileLifecycle.profile(player).get(Profession.values()[data.profession]);
                if(data.reset)p.resetSkills();else p.upgrade(data.branch,data.node);
            } catch(IOException ignored){}
            send(player);
        });
        registrar.playToServer(RewardAction.TYPE,RewardAction.CODEC,(data,context)->{
            if(!(context.player() instanceof ServerPlayer player))return;
            if(data.profession<0||data.profession>=Profession.values().length)return;
            long now=player.serverLevel().getGameTime();
            Long last=LAST_MUTATION.get(player);
            if(last!=null&&now>=last&&now-last<2)return;
            LAST_MUTATION.put(player,now);
            fr.selii0z.emerxld.rewards.RewardService.claim(player,Profession.values()[data.profession],data.milestone,data.collection);
            send(player);
        });
        fr.selii0z.emerxld.ranking.RankingNetwork.register(registrar);
        fr.selii0z.emerxld.workshop.WorkshopNetwork.register(registrar);
        registrar.playToClient(Snapshot.TYPE, Snapshot.CODEC, (data, context) -> ClientProfile.receive(data));
    }
    public static void send(ServerPlayer player){
        long[] xp=new long[Profession.values().length];
        int[] ranks=new int[xp.length*SkillCatalog.COUNT];
        long[] discoveries=new long[xp.length],rewards=new long[xp.length];
        int[] claims=new int[xp.length];
        boolean ok=true;
        try{
            PlayerProfessions profile=ProfileLifecycle.profile(player);
            for(Profession p:Profession.values()){
                ProfessionProgress progress=profile.get(p);
                xp[p.ordinal()]=progress.xp();
                discoveries[p.ordinal()]=progress.discoveries();
                rewards[p.ordinal()]=progress.rewardMask(); claims[p.ordinal()]=progress.collectionClaims();
                System.arraycopy(progress.ranks(),0,ranks,p.ordinal()*SkillCatalog.COUNT,SkillCatalog.COUNT);
            }
        }catch(IOException e){ok=false;}
        PacketDistributor.sendToPlayer(player,new Snapshot(ok,xp,ranks,discoveries,rewards,claims,fr.selii0z.emerxld.server.ServerOptions.wipeAllowed(player.getServer())));
    }
}
