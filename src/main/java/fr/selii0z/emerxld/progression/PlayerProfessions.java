package fr.selii0z.emerxld.progression;

import java.util.EnumMap;
import java.util.Objects;

public final class PlayerProfessions {
    private final EnumMap<Profession, ProfessionProgress> progress = new EnumMap<>(Profession.class);
    public PlayerProfessions() {
        for (Profession p : Profession.values()) progress.put(p, new ProfessionProgress());
    }
    public ProfessionProgress get(Profession p) { return progress.get(Objects.requireNonNull(p)); }
    public int totalLevel() { return progress.values().stream().mapToInt(ProfessionProgress::level).sum(); }
    public long masteredCount() { return progress.values().stream().filter(p -> p.level() == LevelCurve.MAX_LEVEL).count(); }
    public void wipe() { progress.values().forEach(ProfessionProgress::wipe); }
}
