package fr.selii0z.emerxld.storage;
import fr.selii0z.emerxld.progression.*;
import java.util.*;
import java.nio.file.*;
import java.io.*;

public final class ProfileMigrationTest {
    private static void check(boolean value){if(!value)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("emerxld-migration-");
        try{
            UUID id=UUID.randomUUID();
            Path file=dir.resolve(id+".properties");
            Properties old=new Properties();
            old.setProperty("schema","1");
            for(Profession p:Profession.values()){
                old.setProperty(p.id()+".xp",Long.toString(p==Profession.MINER?LevelCurve.threshold(50):0));
                old.setProperty(p.id()+".claimed",p==Profession.MINER?"10,25":"");
            }
            try(var out=Files.newOutputStream(file)){old.store(out,"old profile");}
            var store=new ProfileStore(dir);
            var miner=store.get(id).get(Profession.MINER);
            check(miner.level()==50&&miner.availablePoints()==10);
            check(Long.bitCount(miner.discoveries())==5);
            check(!miner.claimReward(25));
            check(miner.upgrade(0,0));
            store.unload(id);
            var reloaded=new ProfileStore(dir);
            miner=reloaded.get(id).get(Profession.MINER);
            check(miner.level()==50&&miner.ranks()[0]==1);
            check(Long.bitCount(miner.discoveries())==5);
            check(!miner.claimReward(10));
            Properties saved=new Properties();
            try(var in=Files.newInputStream(file)){saved.load(in);}
            check("4".equals(saved.getProperty("schema")));
            saved.setProperty("miner.discoveries",Long.toString(1L<<19));
            try(var out=Files.newOutputStream(file)){saved.store(out,"corrupted profile");}
            try{new ProfileStore(dir).get(id);throw new AssertionError("invalid milestone accepted");}
            catch(IOException expected){}
        }finally{
            try(var files=Files.walk(dir)){
                for(Path f:files.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(f);
            }
        }
    }
}
