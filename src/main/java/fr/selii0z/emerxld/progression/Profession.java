package fr.selii0z.emerxld.progression;

import java.util.List;
import java.util.Locale;

public enum Profession {
    MINER("Mineur", "Rendement", "Rapidité", "Rareté"),
    LUMBERJACK("Bûcheron", "Rendement", "Abattage", "Essences"),
    FARMER("Agriculteur", "Production", "Croissance", "Qualité"),
    FISHER("Pêcheur", "Précision", "Trésors", "Rareté"),
    HUNTER("Chasseur", "Butin", "Pistage", "Trophées"),
    HERBALIST("Herboriste", "Récolte", "Qualité", "Découverte"),
    BREEDER("Éleveur", "Reproduction", "Production", "Génétique"),
    BLACKSMITH("Forgeron", "Armes", "Outils", "Qualité"),
    ARMORER("Armurier", "Protection", "Durabilité", "Qualité"),
    ALCHEMIST("Alchimiste", "Puissance", "Durée", "Économie"),
    COOK("Cuisinier", "Nutrition", "Effets", "Rendement"),
    JEWELER("Joaillier", "Gemmes", "Bijoux", "Bonus"),
    ENCHANTER("Enchanteur", "Puissance", "Économie", "Rareté"),
    ENGINEER("Ingénieur", "Efficacité", "Production", "Technologie"),
    ARCHITECT("Architecte", "Construction", "Précision", "Économie");
    private final String label;
    private final List<String> branches;
    Profession(String label, String... branches) { this.label = label; this.branches = List.of(branches); }
    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String label() { return label; }
    public List<String> branches() { return branches; }
}
