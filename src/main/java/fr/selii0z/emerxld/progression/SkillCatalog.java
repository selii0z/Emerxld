package fr.selii0z.emerxld.progression;

public final class SkillCatalog {
    public static final int BRANCHES=3, PER_BRANCH=5, MAX_RANK=4, COUNT=15;
    private static final String[][] NAMES = {
        {"Extraction","Minerais bonus","Économie","Fortune","Abondance","Précision","Endurance","Vitesse","Efficacité","Maîtrise","Détection","Cristaux","Découverte","Trésors","Émeraude pure"},
        {"Fibres","Rondins bonus","Écorce","Réserves","Abondance","Entaille","Hache légère","Ébranchage","Abattage","Arbre entier","Sève","Essences","Bois ancien","Bois rare","Bois ancestral"},
        {"Semis","Récolte bonus","Moisson","Grenier","Abondance","Germination","Irrigation","Pousse rapide","Replantation","Cycle parfait","Tri","Graines fines","Variétés","Graines rares","Graine primordiale"},
        {"Lancer","Appât","Ferrage","Cadence","Pêche experte","Débris","Coffres","Relique","Trésor rare","Trésor ancien","Espèces","Poisson rare","Poisson géant","Abysses","Perle abyssale"},
        {"Dépeçage","Butin bonus","Collecte","Prélèvement","Abondance","Pistes","Observation","Repérage","Traque","Chasseur expert","Trophées","Cuir rare","Essence","Trophée ancien","Cœur de créature"},
        {"Cueillette","Feuilles bonus","Racines","Réserves","Abondance","Sélection","Séchage","Pureté","Conservation","Qualité parfaite","Flore","Herbes rares","Pollen","Floraison","Fleur éternelle"},
        {"Soins","Fertilité","Portée","Reproduction","Naissances doubles","Collecte","Lait","Laine","Production","Rendement animal","Sélection","Robustesse","Traits rares","Hérédité","Essence vitale"},
        {"Lames","Équilibrage","Tranchant","Armes fines","Arme de maître","Manches","Outils","Résistance","Précision","Outil de maître","Finition","Alliages","Qualité rare","Qualité mythique","Alliage primordial"},
        {"Plaques","Assemblage","Renfort","Protection","Rempart","Entretien","Solidité","Réparation","Endurance","Armure durable","Finition","Sertissage","Qualité rare","Qualité mythique","Plaque cristalline"},
        {"Dosage","Concentration","Catalyse","Puissance","Élixir puissant","Stabilité","Conservation","Fixation","Persistance","Élixir durable","Recyclage","Ingrédients","Économie","Rendement","Essence éthérée"},
        {"Préparation","Portions","Satiété","Nutrition","Festin","Assaisonnement","Infusion","Effets","Recette rare","Plat de maître","Découpe","Cuisson","Conservation","Rendement","Épice divine"},
        {"Taille","Polissage","Clarté","Facettes","Gemme parfaite","Anneaux","Amulettes","Sertissage","Bijou rare","Bijou de maître","Affinité","Résonance","Bonus rare","Harmonie","Joyau ultime"},
        {"Lecture","Runes","Puissance","Gravure","Enchantement maître","Lapis","Expérience","Recyclage","Économie","Rituel sobre","Découverte","Livre rare","Arcanes","Savoir ancien","Fragment arcanique"},
        {"Rouages","Friction","Énergie","Optimisation","Efficacité maître","Assemblage","Composants","Production","Rendement","Chaîne experte","Plans","Circuits","Innovation","Prototype","Noyau énergétique"},
        {"Fondations","Placement","Alignement","Structures","Construction multiple","Mesure","Symétrie","Formes","Précision","Plan parfait","Matériaux","Récupération","Économie","Optimisation","Cristal structurel"}
    };
    private SkillCatalog() {}
    public static String name(Profession p,int branch,int node) {
        return NAMES[p.ordinal()][index(branch,node)];
    }
    public static int index(int branch,int node) {
        if(branch<0||branch>=BRANCHES||node<0||node>=PER_BRANCH) throw new IllegalArgumentException("skill");
        return branch*PER_BRANCH+node;
    }
}
