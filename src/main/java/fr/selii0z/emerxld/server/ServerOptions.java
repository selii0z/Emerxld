package fr.selii0z.emerxld.server;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.util.*;
import java.io.*;
public final class ServerOptions {
    private static final Map<MinecraftServer,Boolean> WIPE=new IdentityHashMap<>();
    private ServerOptions(){}
    public static void load(MinecraftServer server){
        boolean allowed=!server.isDedicatedServer();
        Path file=server.getWorldPath(LevelResource.ROOT).resolve("emerxld").resolve("server.properties");
        try{
            Files.createDirectories(file.getParent());
            Properties p=new Properties();
            if(Files.exists(file)){
                try(var in=Files.newInputStream(file)){p.load(in);}
                allowed="true".equalsIgnoreCase(p.getProperty("allow-profile-wipe",Boolean.toString(allowed)));
            }else{
                p.setProperty("allow-profile-wipe",Boolean.toString(allowed));
                try(var out=Files.newOutputStream(file,StandardOpenOption.CREATE_NEW)){p.store(out,"EMERXLD server settings; restart after editing");}
            }
        }catch(IOException|IllegalArgumentException ex){allowed=false;}
        WIPE.put(server,allowed);
    }
    public static boolean wipeAllowed(MinecraftServer server){return WIPE.getOrDefault(server,false);}
    public static void clear(MinecraftServer server){WIPE.remove(server);}
}
