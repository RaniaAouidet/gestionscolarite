package gestionscolarite.model;

import gestionscolarite.util.Constantes;

/**
 * Programme d'etudes (curriculum) pour une annee/filiere.
 * Contient les definitions de matieres (MatiereDefinition[]) qui sont
 * communes a tous les etudiants inscrits dans ce programme.
 * Gestion manuelle du tableau dynamique (pas de Collections).
 */
public class Programme {
    private String nomProgramme;
    private MatiereDefinition[] matieres;
    private int nbMatieres;

    public Programme(String nomProgramme, int capaciteInitiale) {
        this.nomProgramme = nomProgramme;
        this.matieres = new MatiereDefinition[capaciteInitiale];
        this.nbMatieres = 0;
    }

    // --- Getters ---
    public String getNomProgramme() { return nomProgramme; }
    public int getNbMatieres() { return nbMatieres; }
    public MatiereDefinition[] getMatieres() { return matieres; }

    public MatiereDefinition getMatiere(int index) {
        if (index >= 0 && index < nbMatieres) return matieres[index];
        return null;
    }

    /**
     * Ajoute une matiere au programme. Redimensionne si necessaire.
     */
    public void ajouterMatiere(MatiereDefinition md) {
        if (nbMatieres >= matieres.length) {
            MatiereDefinition[] nouveau = new MatiereDefinition[matieres.length * 2];
            for (int i = 0; i < nbMatieres; i++) nouveau[i] = matieres[i];
            matieres = nouveau;
        }
        matieres[nbMatieres++] = md;
    }

    /**
     * Supprime une matiere du programme par index.
     */
    public void supprimerMatiere(int index) {
        if (index < 0 || index >= nbMatieres) return;
        for (int i = index; i < nbMatieres - 1; i++) {
            matieres[i] = matieres[i + 1];
        }
        matieres[nbMatieres - 1] = null;
        nbMatieres--;
    }

    /**
     * Trouve l'index d'une matiere par nom. Retourne -1 si introuvable.
     */
    public int trouverIndexMatiere(String nom) {
        for (int i = 0; i < nbMatieres; i++) {
            if (matieres[i].getNom().equalsIgnoreCase(nom)) return i;
        }
        return -1;
    }

    /**
     * Affiche toutes les matieres du programme.
     */
    public void afficher() {
        System.out.println("\n--- Programme : " + nomProgramme + " (" + nbMatieres + " matieres) ---");
        if (nbMatieres == 0) {
            System.out.println("  (Aucune matiere definie)");
            return;
        }

        // Afficher par UE
        String[] ues = new String[nbMatieres];
        int nbUes = 0;
        for (int i = 0; i < nbMatieres; i++) {
            String ue = matieres[i].getNomUE();
            boolean existe = false;
            for (int j = 0; j < nbUes; j++) {
                if (ues[j].equals(ue)) { existe = true; break; }
            }
            if (!existe) { ues[nbUes++] = ue; }
        }

        for (int u = 0; u < nbUes; u++) {
            System.out.println("  UE: " + ues[u]);
            for (int i = 0; i < nbMatieres; i++) {
                if (matieres[i].getNomUE().equals(ues[u])) {
                    matieres[i].afficher();
                }
            }
        }
    }
}
