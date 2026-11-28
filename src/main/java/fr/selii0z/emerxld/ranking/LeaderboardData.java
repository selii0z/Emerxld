package fr.selii0z.emerxld.ranking;
import fr.selii0z.emerxld.progression.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.util.FakePlayer;
import java.util.*;

public final class LeaderboardData extends SavedData{
    private record Entry(UUID id,String name,long[] xp){}
    private final Map<UUID,Entry> players=new HashMap<>();
    private static final Factory<LeaderboardData> FACTORY=new Factory<>(LeaderboardData::new,LeaderboardData::load,null);
    public static LeaderboardData get(MinecraftServer server){
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY,"emerxld_leaderboard");
    }
    public void record(ServerPlayer player,PlayerProfessions profile){
        if(player instanceof FakePlayer)return;
        long[] xp=new long[Profession.values().length];
        for(Profession p:Profession.values())xp[p.ordinal()]=profile.get(p).xp();
        String name=player.getGameProfile().getName();
        Entry previous=players.get(player.getUUID());
        if(previous!=null&&previous.name.equals(name)&&Arrays.equals(previous.xp,xp))return;
        players.put(player.getUUID(),new Entry(player.getUUID(),name,xp));setDirty();
    }
    private static long score(Entry e,int p){
        if(p>=0)return e.xp[p];
        long total=0;for(long x:e.xp)total+=x;return total;
    }
    private static int level(Entry e,int p){
        if(p>=0)return LevelCurve.level(e.xp[p]);
        int total=0;for(long x:e.xp)total+=LevelCurve.level(x);return total;
    }
    public RankingNetwork.Result rank(UUID requester,int p){
        List<Entry> sorted=players.values().stream().sorted(Comparator.<Entry>comparingInt(e->level(e,p)).reversed()
            .thenComparing(Comparator.<Entry>comparingLong(e->score(e,p)).reversed()).thenComparing(e->e.id)).toList();
        List<RankingNetwork.Row> rows=new ArrayList<>();
        int own=0;
        for(int i=0;i<sorted.size();i++){
            Entry e=sorted.get(i);
            if(i<10)rows.add(new RankingNetwork.Row(e.name,level(e,p),score(e,p)));
            if(e.id.equals(requester))own=i+1;
        }
        return new RankingNetwork.Result(p,sorted.size(),own,rows);
    }
    private static LeaderboardData load(CompoundTag tag,HolderLookup.Provider lookup){
        var result=new LeaderboardData();
        var list=tag.getList("players",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){
            CompoundTag t=list.getCompound(i);long[] xp=t.getLongArray("xp");String name=t.getString("name");
            if(!t.hasUUID("id")||xp.length!=Profession.values().length||name.isBlank()||name.length()>64)continue;
            for(int j=0;j<xp.length;j++)xp[j]=Math.clamp(xp[j],0,LevelCurve.maxXp());
            UUID id=t.getUUID("id");result.players.put(id,new Entry(id,name,xp));
        }
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider lookup){
        ListTag list=new ListTag();
        for(Entry e:players.values()){
            CompoundTag t=new CompoundTag();t.putUUID("id",e.id);t.putString("name",e.name);t.putLongArray("xp",e.xp);list.add(t);
        }
        tag.put("players",list);return tag;
    }
}
