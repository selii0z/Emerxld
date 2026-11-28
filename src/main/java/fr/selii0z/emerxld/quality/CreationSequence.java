package fr.selii0z.emerxld.quality;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.UUID;

/** Global world counter; identity also includes an independent UUID to avoid collisions after backup restore. */
final class CreationSequence extends SavedData {
    private long next=1;
    private static final Factory<CreationSequence> FACTORY=new Factory<>(CreationSequence::new,CreationSequence::load,null);
    static CreationSequence get(ServerLevel level){
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY,"emerxld_creation_sequence");
    }
    private static CreationSequence load(CompoundTag tag,HolderLookup.Provider registries){
        CreationSequence data=new CreationSequence();
        data.next=Math.max(1,tag.getLong("next"));
        return data;
    }
    @Override public CompoundTag save(CompoundTag tag,HolderLookup.Provider registries){
        tag.putLong("next",next);return tag;
    }
    long allocate(){
        if(next==Long.MAX_VALUE)throw new IllegalStateException("creation counter exhausted");
        long serial=next++;setDirty();return serial;
    }
}
