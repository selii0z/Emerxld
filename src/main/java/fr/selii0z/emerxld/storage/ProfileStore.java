package fr.selii0z.emerxld.storage;

import fr.selii0z.emerxld.progression.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

/** One instance per world. Access only on the server thread. */
public final class ProfileStore {
    private final Path directory;
    private final Map<UUID, Entry> loaded = new HashMap<>();
    private static final String SCHEMA = "4";
    private static final class Entry {
        final PlayerProfessions profile;
        Properties saved;
        Entry(PlayerProfessions profile, Properties saved) { this.profile = profile; this.saved = saved; }
    }
    public ProfileStore(Path directory) { this.directory = Objects.requireNonNull(directory); }
    private Path file(UUID id) { return directory.resolve(id + ".properties"); }

    public PlayerProfessions get(UUID id) throws IOException {
        Objects.requireNonNull(id);
        Entry cached = loaded.get(id);
        if (cached != null) return cached.profile;
        PlayerProfessions profile = new PlayerProfessions();
        Properties source = null;
        try (InputStream in = Files.newInputStream(file(id))) {
            source = new Properties();
            source.load(in);
            decode(source, profile);
        } catch (NoSuchFileException e) {
            if (!Files.notExists(file(id))) throw e;
            source = null;
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid EMERXLD profile " + id + "; original preserved", e);
        }
        loaded.put(id, new Entry(profile, source));
        return profile;
    }
    private static void decode(Properties p, PlayerProfessions profile) {
        String schema = p.getProperty("schema");
        if (!SCHEMA.equals(schema) && !"3".equals(schema) && !"2".equals(schema) && !"1".equals(schema)) throw new IllegalArgumentException("unsupported schema");
        for (Profession profession : Profession.values()) {
            String prefix = profession.id() + ".";
            String xp = p.getProperty(prefix + "xp");
            String claims = p.getProperty(prefix + "claimed");
            if (xp == null || claims == null) throw new IllegalArgumentException("missing " + prefix);
            int[] milestones = claims.isEmpty() ? new int[0] :
                Arrays.stream(claims.split(",", -1)).mapToInt(Integer::parseInt).toArray();
            ProfessionProgress progress = profile.get(profession);
            progress.restore(Long.parseLong(xp), milestones);
            if (!"1".equals(schema)) {
                String ranks = p.getProperty(prefix + "skills");
                if(ranks==null) throw new IllegalArgumentException("missing skills");
                progress.restoreSkills(Arrays.stream(ranks.split(",",-1)).mapToInt(Integer::parseInt).toArray());
            }
            else progress.resetSkills();
            String discoveries=p.getProperty(prefix+"discoveries");
            if((SCHEMA.equals(schema)||"3".equals(schema))&&discoveries==null)throw new IllegalArgumentException("missing discoveries");
            progress.restoreDiscoveries(discoveries==null?0:Long.parseLong(discoveries));
            String collectionClaims=p.getProperty(prefix+"collectionClaims");
            if(SCHEMA.equals(schema)&&collectionClaims==null)throw new IllegalArgumentException("missing collection claims");
            progress.restoreCollectionClaims(collectionClaims==null?0:Integer.parseInt(collectionClaims));
        }
    }
    private static Properties encode(PlayerProfessions profile) {
        Properties p = new Properties();
        p.setProperty("schema", SCHEMA);
        for (Profession profession : Profession.values()) {
            ProfessionProgress progress = profile.get(profession);
            String prefix = profession.id() + ".";
            p.setProperty(prefix + "xp", Long.toString(progress.xp()));
            p.setProperty(prefix+"discoveries",Long.toString(progress.discoveries()));
            p.setProperty(prefix+"collectionClaims",Integer.toString(progress.collectionClaims()));
            p.setProperty(prefix + "skills", Arrays.stream(progress.ranks()).mapToObj(Integer::toString).collect(Collectors.joining(",")));
            p.setProperty(prefix + "claimed", Arrays.stream(progress.claimedMilestones())
                .mapToObj(Integer::toString).collect(Collectors.joining(",")));
        }
        return p;
    }
    public void save(UUID id) throws IOException {
        Entry entry = loaded.get(id);
        if (entry == null) return;
        Properties next = encode(entry.profile);
        if (next.equals(entry.saved)) return;
        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, id + ".", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temporary)) {
                next.store(out, "EMERXLD profile");
            }
            try {
                Files.move(temporary, file(id), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, file(id), StandardCopyOption.REPLACE_EXISTING);
            }
            entry.saved = next;
        } finally { Files.deleteIfExists(temporary); }
    }
    public void saveAll() throws IOException {
        IOException failure = null;
        for (UUID id : List.copyOf(loaded.keySet())) {
            try { save(id); }
            catch (IOException e) {
                if (failure == null) failure = new IOException("One or more EMERXLD profiles could not be saved");
                failure.addSuppressed(e);
            }
        }
        if (failure != null) throw failure;
    }
    public void unload(UUID id) throws IOException {
        save(id);
        loaded.remove(id);
    }
    public void wipe(UUID id) throws IOException {
        PlayerProfessions profile = get(id);
        Properties before=encode(profile);
        profile.wipe();
        try{save(id);}catch(IOException e){decode(before,profile);throw e;}
    }
}
