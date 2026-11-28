package fr.selii0z.emerxld.gameplay;

import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import java.io.IOException;
import java.util.*;

final class AdvancedHarvest {
    private record BreakToken(ServerLevel level,BlockPos pos,BlockState state,Profession profession,long tick){}
    private static final Map<ServerPlayer,BreakToken> BREAKS=new WeakHashMap<>();
    private static final Map<MinecraftServer,ArrayDeque<Runnable>> JOBS=new IdentityHashMap<>();
    private static final Set<ServerPlayer> FELLING=Collections.newSetFromMap(new IdentityHashMap<>());
    private AdvancedHarvest(){}
    static void register(){
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST,AdvancedHarvest::drops);
        NeoForge.EVENT_BUS.addListener(AdvancedHarvest::tick);
        NeoForge.EVENT_BUS.addListener(AdvancedHarvest::stop);
    }
    static void remember(BlockEvent.BreakEvent e,Profession p,long allowed){
        if(allowed>0&&e.getPlayer() instanceof ServerPlayer player&&e.getLevel() instanceof ServerLevel level&&fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).advancedSkills()&&fr.selii0z.emerxld.server.ServerOptions.get(player.getServer()).skillBonuses())
            BREAKS.put(player,new BreakToken(level,e.getPos().immutable(),e.getState(),p,level.getGameTime()));
    }
    private static boolean enqueue(MinecraftServer server,Runnable task){
        if(server==null)return false;
        var q=JOBS.computeIfAbsent(server,s->new ArrayDeque<>());
        if(q.size()>=256)return false;
        q.addLast(task);return true;
    }
    private static void tick(ServerTickEvent.Post e){
        MinecraftServer server=e.getServer();
        BREAKS.entrySet().removeIf(x->x.getKey().getServer()==server&&x.getValue().level.getGameTime()>x.getValue().tick);
        var q=JOBS.get(server);
        if(q==null)return;
        for(int i=0,n=Math.min(32,q.size());i<n;i++){
            Runnable job=q.pollFirst();
            if(job!=null)try{job.run();}catch(RuntimeException ex){
                com.mojang.logging.LogUtils.getLogger().error("EMERXLD deferred harvest action failed",ex);
            }
        }
    }
    private static void stop(ServerStoppingEvent e){
        JOBS.remove(e.getServer());
        BREAKS.keySet().removeIf(p->p.getServer()==e.getServer());
    }
    private static boolean valid(ServerPlayer p,ServerLevel level,BlockPos pos){
        return p.isAlive()&&ProfessionEvents.eligible(p)&&p.serverLevel()==level&&
            level.hasChunkAt(pos)&&level.getWorldBorder().isWithinBounds(pos)&&p.mayInteract(level,pos)&&
            p.distanceToSqr(Vec3.atCenterOf(pos))<=20.25;
    }
    private static void drops(BlockDropsEvent e){
        if(e.isCanceled()||!(e.getBreaker() instanceof ServerPlayer p)||!ProfessionEvents.eligible(p))return;
        BreakToken token=BREAKS.remove(p);
        if(token==null||token.level!=e.getLevel()||!token.pos.equals(e.getPos())||
           !token.state.equals(e.getState())||token.tick!=e.getLevel().getGameTime())return;
        try{
            int[] ranks=ProfileLifecycle.profile(p).get(token.profession).ranks();
            int chance=AdvancedSkills.harvestChance(token.profession,ranks);
            if(chance>0&&p.getRandom().nextInt(100)<chance){
                for(ItemEntity entity:e.getDrops()){
                    ItemStack stack=entity.getItem();
                    if(allowedBonus(token.profession,stack)&&stack.getCount()<stack.getMaxStackSize()){
                        ItemStack copy=stack.copy();copy.grow(1);entity.setItem(copy);break;
                    }
                }
            }
            if(token.profession==Profession.FARMER&&e.getTool().getItem() instanceof HoeItem&&
               p.getRandom().nextInt(100)<AdvancedSkills.replantChance(ranks)){
                Item seed=seed(token.state.getBlock());
                if(seed!=null)enqueue(p.getServer(),()->replant(p,token,seed));
            }
            if(token.profession==Profession.LUMBERJACK&&e.getTool().getItem() instanceof AxeItem&&
               p.isShiftKeyDown()&&!FELLING.contains(p)){
                int limit=AdvancedSkills.trunkLimit(ranks);
                if(limit>0)enqueue(p.getServer(),()->fell(p,token,limit));
            }
        }catch(IOException ignored){}
    }
    private static boolean allowedBonus(Profession p,ItemStack s){
        if(s.isEmpty()||s.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA))return false;
        return switch(p){
            case MINER -> s.is(Items.RAW_IRON)||s.is(Items.RAW_COPPER)||s.is(Items.RAW_GOLD)||s.is(Items.COAL)||
                          s.is(Items.REDSTONE)||s.is(Items.LAPIS_LAZULI)||s.is(Items.QUARTZ);
            case LUMBERJACK -> s.getItem() instanceof BlockItem b&&b.getBlock().defaultBlockState().is(BlockTags.LOGS);
            case FARMER -> s.is(Items.WHEAT)||s.is(Items.CARROT)||s.is(Items.POTATO)||s.is(Items.BEETROOT)||s.is(Items.NETHER_WART);
            case HERBALIST -> s.getItem() instanceof BlockItem b&&b.getBlock().defaultBlockState().is(BlockTags.FLOWERS);
            default -> false;
        };
    }
    private static Item seed(Block b){
        if(b==Blocks.WHEAT)return Items.WHEAT_SEEDS;
        if(b==Blocks.CARROTS)return Items.CARROT;
        if(b==Blocks.POTATOES)return Items.POTATO;
        if(b==Blocks.BEETROOTS)return Items.BEETROOT_SEEDS;
        if(b==Blocks.NETHER_WART)return Items.NETHER_WART;
        return null;
    }
    private static void replant(ServerPlayer p,BreakToken token,Item seed){
        ServerLevel level=token.level;BlockPos pos=token.pos;
        if(!valid(p,level,pos)||!level.isEmptyBlock(pos))return;
        BlockState young=token.state.getBlock().defaultBlockState();
        if(!young.canSurvive(level,pos))return;
        var inv=p.getInventory();
        int slot=-1;
        for(int i=0;i<36;i++)if(inv.getItem(i).is(seed)){slot=i;break;}
        if(slot<0)return;
        BlockSnapshot snapshot=BlockSnapshot.create(level.dimension(),level,pos,3);
        if(!level.setBlock(pos,young,3))return;
        if(EventHooks.onBlockPlace(p,snapshot,Direction.UP)){
            snapshot.restore(3);return;
        }
        if(!inv.getItem(slot).is(seed)){snapshot.restore(3);return;}
        inv.getItem(slot).shrink(1);inv.setChanged();
    }
    private static void fell(ServerPlayer p,BreakToken token,int limit){
        if(!valid(p,token.level,token.pos)||!token.level.isEmptyBlock(token.pos)||!p.isShiftKeyDown()||
           !(p.getMainHandItem().getItem() instanceof AxeItem))return;
        ServerLevel level=token.level;Block block=token.state.getBlock();
        // Vanilla trunks only; require nearby leaves, never force-load a chunk.
        if(!BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals("minecraft"))return;
        boolean leaves=false;
        for(BlockPos check:BlockPos.betweenClosed(token.pos.offset(-2,1,-2),token.pos.offset(2,8,2)))
            if(level.hasChunkAt(check)&&level.getBlockState(check).is(BlockTags.LEAVES)){leaves=true;break;}
        if(!leaves)return;
        FELLING.add(p);
        try{
            for(int i=1;i<=limit;i++){
                BlockPos pos=token.pos.above(i);
                if(!valid(p,level,pos)||level.getBlockState(pos).getBlock()!=block||
                   PlacementHistory.get(level).isPlacedResource(pos)||!(p.getMainHandItem().getItem() instanceof AxeItem))break;
                if(!p.gameMode.destroyBlock(pos))break;
            }
        }finally{FELLING.remove(p);}
    }
    static void rememberBirth(BabyEntitySpawnEvent e){
        if(!(e.getCausedByPlayer() instanceof ServerPlayer p)||!(e.getParentA() instanceof Animal a)||
           !(e.getParentB() instanceof Animal b)||e.getChild()==null)return;
        if(!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).advancedSkills()||!fr.selii0z.emerxld.server.ServerOptions.get(p.getServer()).skillBonuses())return;
        AgeableMob child=e.getChild();
        if(!BuiltInRegistries.ENTITY_TYPE.getKey(a.getType()).getNamespace().equals("minecraft")||
           !BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).getNamespace().equals("minecraft"))return;
        try{
            int reduction=AdvancedSkills.breedingCooldownReduction(ProfileLifecycle.profile(p).get(Profession.BREEDER).ranks());
            if(reduction<=0)return;
            ServerLevel level=p.serverLevel();
            enqueue(p.getServer(),()->{
                if(!ProfessionEvents.eligible(p)||p.serverLevel()!=level||a.level()!=level||b.level()!=level||
                   level.getEntity(child.getUUID())!=child||!child.isAlive()||!a.isAlive()||!b.isAlive())return;
                if(a.getAge()>0)a.setAge(Math.max(1,a.getAge()-reduction));
                if(b.getAge()>0)b.setAge(Math.max(1,b.getAge()-reduction));
            });
        }catch(IOException ignored){}
    }
}
