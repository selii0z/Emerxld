package fr.selii0z.emerxld.storage;

import fr.selii0z.emerxld.progression.*;
import java.nio.file.*;
import java.util.UUID;

public final class ProfileStoreSmokeTest {
    private static void check(boolean value) {
        if (!value) throw new AssertionError();
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("emerxld-test");
        UUID id = UUID.randomUUID(), other = UUID.randomUUID();
        ProfileStore first = new ProfileStore(dir);
        ProfessionProgress miner = first.get(id).get(Profession.MINER);
        miner.grantXp(Long.MAX_VALUE);
        check(miner.level() == 200);
        check(miner.claimReward(50));
        check(!miner.claimReward(50));
        first.unload(id);
        ProfileStore second = new ProfileStore(dir);
        miner = second.get(id).get(Profession.MINER);
        check(miner.level() == 200);
        check(!miner.claimReward(50));
        check(second.get(other).get(Profession.MINER).level() == 1);
        second.wipe(id);
        check(new ProfileStore(dir).get(id).get(Profession.MINER).level() == 1);
        Files.writeString(dir.resolve(id + ".properties"), "schema=999");
        try { new ProfileStore(dir).get(id); throw new AssertionError("corrupt file accepted"); }
        catch (java.io.IOException expected) {}
        check(Files.readString(dir.resolve(id + ".properties")).equals("schema=999"));
    }
}
