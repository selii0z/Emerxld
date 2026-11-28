package fr.selii0z.emerxld.server;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.util.*;
import java.io.*;
public final class ServerOptions {
    private static final Map<MinecraftServer,BalanceSettings> SETTINGS=new IdentityHashMap<>();
    private static final BalanceSettings SAFE=BalanceSettings.parse(new Properties(),false,s->{});
    private ServerOptions(){}
    public static void load(MinecraftServer server){
        boolean defaultWipe=!server.isDedicatedServer();
        Path file=server.getWorldPath(LevelResource.ROOT).resolve("emerxld").resolve("server.properties");
        try{
            Files.createDirectories(file.getParent());
            Properties p=new Properties();
            if(Files.exists(file)){
                try(var in=Files.newInputStream(file)){p.load(in);}
            }else{
                p=BalanceSettings.defaults(defaultWipe);
                try(var out=Files.newOutputStream(file,StandardOpenOption.CREATE_NEW)){p.store(out,"EMERXLD server settings; restart after editing");}
            }
            SETTINGS.put(server,BalanceSettings.parse(p,defaultWipe,s->LogUtils.getLogger().warn("EMERXLD: {}",s)));
        }catch(IOException|IllegalArgumentException ex){
            LogUtils.getLogger().error("EMERXLD settings unavailable; using safe defaults",ex);
            SETTINGS.put(server,SAFE);
        }
    }
    public static BalanceSettings get(MinecraftServer server){return SETTINGS.getOrDefault(server,SAFE);}
    public static boolean wipeAllowed(MinecraftServer server){return get(server).wipeAllowed();}
    public static void clear(MinecraftServer server){SETTINGS.remove(server);}
}
