package gestionscolarite.model;

/**
 * Represente un groupe d'etudiants (Composition).
 * Gestion manuelle du tableau dynamique (redimensionnement x2).
 */
public class Groupe {
    private String nomGroupe;
    private Etudiant[] etudiants;
    private int nbEtudiants;

    public Groupe(String nomGroupe, int capaciteInitiale) {
        this.nomGroupe = nomGroupe;
        this.etudiants = new Etudiant[capaciteInitiale];
        this.nbEtudiants = 0;
    }

    // --- Getters ---
    public String getNomGroupe() { return nomGroupe; }
    public int getNbEtudiants() { return nbEtudiants; }

    public Etudiant getEtudiant(int index) {
        if (index >= 0 && index < nbEtudiants) return etudiants[index];
        return null;
    }

    /**
     * Ajoute un etudiant. Redimensionne le tableau si plein.
     */
    public void ajouterEtudiant(Etudiant e) {
        if (nbEtudiants >= etudiants.length) {
            int nouvelleTaille = etudiants.length * 2;
            Etudiant[] nouveauTableau = new Etudiant[nouvelleTaille];
            for (int i = 0; i < nbEtudiants; i++) nouveauTableau[i] = etudiants[i];
            etudiants = nouveauTableau;
        }
        etudiants[nbEtudiants++] = e;
    }

    /**
     * Trouve l'index d'un etudiant par son ID. Retourne -1 si introuvable.
     */
    public int trouverIndexEtudiant(int id) {
        for (int i = 0; i < nbEtudiants; i++) {
            if (etudiants[i] != null && etudiants[i].getId() == id) return i;
        }
        return -1;
    }

    /**
     * Supprime un etudiant par index (decalage des elements).
     */
    public void supprimerEtudiant(int index) {
        if (index < 0 || index >= nbEtudiants) return;
        for (int i = index; i < nbEtudiants - 1; i++) {
            etudiants[i] = etudiants[i + 1];
        }
        etudiants[nbEtudiants - 1] = null;
        nbEtudiants--;
    }
}
