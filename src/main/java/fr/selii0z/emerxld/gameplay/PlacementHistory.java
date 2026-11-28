package fr.selii0z.emerxld.gameplay;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

/** Per-dimension history, persisted with the world. Server thread only. */
public final class PlacementHistory extends SavedData {
    private static final Factory<PlacementHistory> FACTORY = new Factory<>(PlacementHistory::new, PlacementHistory::load, null);
    private final LongOpenHashSet placedResources = new LongOpenHashSet();
    private final LongOpenHashSet creditedBuilding = new LongOpenHashSet();
    public static PlacementHistory get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, "emerxld_placements");
    }
    public static PlacementHistory load(CompoundTag tag, HolderLookup.Provider registries) {
        PlacementHistory result = new PlacementHistory();
        result.placedResources.addAll(new LongOpenHashSet(tag.getLongArray("resources")));
        result.creditedBuilding.addAll(new LongOpenHashSet(tag.getLongArray("building")));
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("resources", placedResources.toLongArray());
        tag.putLongArray("building", creditedBuilding.toLongArray());
        return tag;
    }
    public void markResource(BlockPos pos) {
        if (placedResources.add(pos.asLong())) setDirty();
    }
    public boolean isPlacedResource(BlockPos pos){return placedResources.contains(pos.asLong());}
    public boolean removeResource(BlockPos pos) {
        boolean found = placedResources.remove(pos.asLong());
        if (found) setDirty();
        return found;
    }
    public boolean firstBuild(BlockPos pos) {
        boolean added = creditedBuilding.add(pos.asLong());
        if (added) setDirty();
        return added;
    }
}
