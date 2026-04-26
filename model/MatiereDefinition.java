package gestionscolarite.model;

/**
 * Definition d'une matiere dans le programme d'etudes (template/modele).
 * Contient les informations FIXES d'une matiere : nom, UE, coefficient, professeur.
 * Les notes et absences sont specifiques a chaque etudiant (dans Matiere).
 */
public class MatiereDefinition {
    private String nom;
    private String nomUE;
    private double coefficient;
    private Professeur enseignant;

    public MatiereDefinition(String nom, String nomUE, double coefficient, Professeur enseignant) {
        this.nom = nom;
        this.nomUE = nomUE;
        this.coefficient = coefficient;
        this.enseignant = enseignant;
    }

    // --- Getters ---
    public String getNom() { return nom; }
    public String getNomUE() { return nomUE; }
    public double getCoefficient() { return coefficient; }
    public Professeur getEnseignant() { return enseignant; }

    // --- Setters ---
    public void setEnseignant(Professeur enseignant) { this.enseignant = enseignant; }

    /**
     * Affiche cette definition de matiere.
     */
    public void afficher() {
        String profNom = (enseignant != null) ? enseignant.getNom() + " " + enseignant.getPrenom() : "Non assigne";
        System.out.printf("  %-15s | UE: %-20s | Coeff: %.1f | Prof: %s\n",
                nom, nomUE, coefficient, profNom);
    }
}
