package fr.selii0z.emerxld.gameplay;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

final class BrewClaims extends SavedData {
    private static final Factory<BrewClaims> FACTORY = new Factory<>(BrewClaims::new, BrewClaims::load, null);
    private final Set<UUID> tokens = new HashSet<>();
    static BrewClaims get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "emerxld_brew_claims");
    }
    private static BrewClaims load(CompoundTag tag, HolderLookup.Provider registries) {
        BrewClaims result = new BrewClaims();
        long[] pairs = tag.getLongArray("tokens");
        for (int i = 0; i + 1 < pairs.length; i += 2)
            result.tokens.add(new UUID(pairs[i], pairs[i + 1]));
        return result;
    }
    @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        long[] pairs = new long[tokens.size() * 2];
        int i = 0;
        for (UUID token : tokens) {
            pairs[i++] = token.getMostSignificantBits();
            pairs[i++] = token.getLeastSignificantBits();
        }
        tag.putLongArray("tokens", pairs);
        return tag;
    }
    boolean claim(UUID token) {
        if (!tokens.add(token)) return false;
        setDirty();
        return true;
    }
}
