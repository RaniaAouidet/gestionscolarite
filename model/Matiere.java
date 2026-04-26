package gestionscolarite.model;

import gestionscolarite.util.Constantes;

/**
 * Represente une matiere (sujet) dans le programme GT.
 * Association : chaque matiere est enseignee par un Professeur.
 * Regle metier : > 3 absences = Elimine (note = 0).
 */
public class Matiere {
    private String nom;
    private String nomUE;
    private double coefficient;
    private double noteDS;
    private double noteExamen;
    private int nbAbsences;
    private Professeur enseignant; // Association

    public Matiere(String nom, String nomUE, double coefficient, double noteDS, double noteExamen, int nbAbsences, Professeur enseignant) {
        this.nom = nom;
        this.nomUE = nomUE;
        this.coefficient = coefficient;
        this.noteDS = noteDS;
        this.noteExamen = noteExamen;
        this.nbAbsences = nbAbsences;
        this.enseignant = enseignant;
    }

    /**
     * Cree une Matiere a partir d'une MatiereDefinition (template du programme).
     * Les notes et absences sont initialisees a 0.
     */
    public Matiere(MatiereDefinition def) {
        this.nom = def.getNom();
        this.nomUE = def.getNomUE();
        this.coefficient = def.getCoefficient();
        this.enseignant = def.getEnseignant();
        this.noteDS = 0;
        this.noteExamen = 0;
        this.nbAbsences = 0;
    }

    // --- Getters ---
    public String getNom() { return nom; }
    public String getNomUE() { return nomUE; }
    public double getCoefficient() { return coefficient; }
    public double getNoteDS() { return noteDS; }
    public double getNoteExamen() { return noteExamen; }
    public int getNbAbsences() { return nbAbsences; }
    public Professeur getEnseignant() { return enseignant; }

    // --- Setters ---
    public void setNoteDS(double noteDS) { this.noteDS = noteDS; }
    public void setNoteExamen(double noteExamen) { this.noteExamen = noteExamen; }
    public void setNbAbsences(int nbAbsences) { this.nbAbsences = nbAbsences; }
    public void setEnseignant(Professeur enseignant) { this.enseignant = enseignant; }

    /**
     * Raccourci pour modifier les deux notes en une fois.
     */
    public void setNotes(double ds, double examen) {
        this.noteDS = ds;
        this.noteExamen = examen;
    }

    /**
     * Regle metier : + de 3 absences = Elimine.
     */
    public boolean estElimine() {
        return this.nbAbsences > Constantes.SEUIL_ABSENCES;
    }

    /**
     * Moyenne = 30% DS + 70% Examen. Retourne 0 si elimine.
     */
    public double getMoyenneMatiere() {
        if (estElimine()) return 0.0;
        return (this.noteDS * Constantes.COEFF_DS) + (this.noteExamen * Constantes.COEFF_EXAMEN);
    }
}
