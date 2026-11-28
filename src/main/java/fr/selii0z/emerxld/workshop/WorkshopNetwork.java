package fr.selii0z.emerxld.workshop;

import fr.selii0z.emerxld.equipment.*;
import fr.selii0z.emerxld.progression.*;
import fr.selii0z.emerxld.quality.CraftSignature;
import fr.selii0z.emerxld.storage.ProfileLifecycle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import java.util.*;
import java.io.IOException;

public final class WorkshopNetwork{
    public static final int CREATE=0,UPGRADE=1,CONVERT=2,MAXIMUM=3,INVALID=4;
    private static final Map<ServerPlayer,Session> SESSIONS=new WeakHashMap<>();
    private record Session(ServerLevel level,BlockPos pos,Profession profession,long nonce,long expires,long sent,
                           ItemStack main,ItemStack off){}
    private WorkshopNetwork(){}
    public record View(boolean opening,long nonce,int profession,int level,int points,int floor,int mode,int target,
                       boolean tool,boolean ready,String status,int availableA,int availableB) implements CustomPacketPayload{
        public static final Type<View> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","workshop_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf,View> CODEC=StreamCodec.of((buf,v)->{
            buf.writeBoolean(v.opening);buf.writeLong(v.nonce);buf.writeVarInt(v.profession);buf.writeVarInt(v.level);
            buf.writeVarInt(v.points);buf.writeVarInt(v.floor);buf.writeVarInt(v.mode);buf.writeVarInt(v.target);
            buf.writeBoolean(v.tool);buf.writeBoolean(v.ready);buf.writeUtf(v.status,160);
            buf.writeVarInt(v.availableA);buf.writeVarInt(v.availableB);
        },buf->new View(buf.readBoolean(),buf.readLong(),buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),
            buf.readVarInt(),buf.readVarInt(),buf.readVarInt(),buf.readBoolean(),buf.readBoolean(),buf.readUtf(160),
            buf.readVarInt(),buf.readVarInt()));
        @Override public Type<View> type(){return TYPE;}
    }
    public record Action(long nonce,boolean craft) implements CustomPacketPayload{
        public static final Type<Action> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath("emerxld","workshop_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf,Action> CODEC=StreamCodec.of(
            (buf,v)->{buf.writeLong(v.nonce);buf.writeBoolean(v.craft);},buf->new Action(buf.readLong(),buf.readBoolean()));
        @Override public Type<Action> type(){return TYPE;}
    }
    public static void register(PayloadRegistrar r){
        r.playToClient(View.TYPE,View.CODEC,(v,c)->fr.selii0z.emerxld.client.WorkshopClient.receive(v));
        r.playToServer(Action.TYPE,Action.CODEC,(a,c)->{
            if(c.player() instanceof ServerPlayer p)handle(p,a);
        });
    }
    public static void open(ServerPlayer p,BlockPos pos,Profession profession){
        if(!valid(p,p.serverLevel(),pos,profession))return;
        send(p,p.serverLevel(),pos.immutable(),profession,true);
    }
    private static boolean valid(ServerPlayer p,ServerLevel level,BlockPos pos,Profession profession){
        return p.isAlive()&&!(p instanceof FakePlayer)&&!p.isCreative()&&!p.isSpectator()&&p.serverLevel()==level&&
            level.hasChunkAt(pos)&&level.getWorldBorder().isWithinBounds(pos)&&p.mayInteract(level,pos)&&
            p.distanceToSqr(Vec3.atCenterOf(pos))<=36.0&&
            level.getBlockState(pos).getBlock() instanceof WorkshopBlock b&&b.profession()==profession;
    }
    private static void handle(ServerPlayer p,Action a){
        Session s=SESSIONS.get(p);
        if(s==null||s.nonce()!=a.nonce())return;
        long now=s.level().getGameTime();
        if(now>s.expires()||!valid(p,s.level(),s.pos(),s.profession())){
            SESSIONS.remove(p);
            PacketDistributor.sendToPlayer(p,new View(false,s.nonce(),s.profession().ordinal(),1,0,0,INVALID,-1,false,false,"Atelier hors de portée ou session expirée.",0,0));
            return;
        }
        if(now-s.sent()<3)return;
        SESSIONS.remove(p);
        if(a.craft()&&(!ItemStack.matches(s.main(),p.getMainHandItem())||!ItemStack.matches(s.off(),p.getOffhandItem()))){
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("EMERXLD — Objet en main modifié. Vérifie la nouvelle recette."));
        }else if(a.craft()){
            View current=describe(p,s.profession(),false,s.nonce());
            if(current.ready())WorkshopInteraction.execute(p,s.profession());
        }
        send(p,s.level(),s.pos(),s.profession(),false);
    }
    private static void send(ServerPlayer p,ServerLevel level,BlockPos pos,Profession profession,boolean opening){
        long nonce=UUID.randomUUID().getLeastSignificantBits();
        long now=level.getGameTime();
        SESSIONS.put(p,new Session(level,pos,profession,nonce,now+1200,now,p.getMainHandItem().copy(),p.getOffhandItem().copy()));
        PacketDistributor.sendToPlayer(p,describe(p,profession,opening,nonce));
    }
    private static View describe(ServerPlayer p,Profession profession,boolean opening,long nonce){
        ItemStack held=p.getMainHandItem();
        int target=0,mode=CREATE;boolean tool=false;
        var definition=ProfessionalTools.definition(held);
        if(held.getItem() instanceof ProfessionalItem gear){
            if(gear.profession()!=profession)mode=INVALID;
            else if(ProfessionalTools.matchesConversion(profession,p.getOffhandItem())){mode=CONVERT;target=gear.tier().ordinal();tool=true;}
            else{mode=UPGRADE;target=gear.tier().ordinal()+1;}
        }else if(definition!=null){
            if(definition.profession()!=profession)mode=INVALID;
            else{mode=UPGRADE;target=definition.tier().ordinal()+1;tool=true;}
        }else if(!held.isEmpty())mode=INVALID;
        if(target>=EquipmentTier.values().length)mode=MAXIMUM;
        int level=1,points=0,floor=CraftSignature.quality(held).ordinal(),a=0,b=0;
        boolean ready=false;String status;
        try{
            var progress=ProfileLifecycle.profile(p).get(profession);
            level=progress.level();points=CraftSignature.effectivePoints(p,profession,progress);
            if(mode==INVALID){status="Objet incompatible en main.";target=-1;}
            else if(mode==MAXIMUM){status="Palier maximum atteint.";target=-1;}
            else{
                var tier=EquipmentTier.values()[target];
                var costs=WorkshopRecipes.costs(profession,tier);
                if(mode!=CONVERT){a=count(p,costs.get(0).item());b=count(p,costs.get(1).item());}
                if(level<tier.level())status="Niveau "+tier.level()+" requis.";
                else if(mode==UPGRADE&&tool&&(held.isEnchanted()||held.has(DataComponents.CUSTOM_NAME)))status="Outil enchanté ou renommé : amélioration bloquée.";
                else if(mode!=CONVERT&&(a<costs.get(0).count()||b<costs.get(1).count()))status="Ingrédients manquants.";
                else{status="Fabrication disponible";ready=true;}
            }
        }catch(IOException ex){status="Profil indisponible.";mode=INVALID;target=-1;}
        return new View(opening,nonce,profession.ordinal(),level,points,floor,mode,target,tool,ready,status,a,b);
    }
    private static int count(ServerPlayer p,net.minecraft.world.item.Item item){
        int count=0;for(int i=0;i<36;i++){ItemStack s=p.getInventory().getItem(i);if(s.is(item))count+=s.getCount();}return count;
    }
}
