package gestionscolarite.model;

import gestionscolarite.util.Constantes;

/**
 * Represente un etudiant en GT a ENET'Com.
 * Composition : contient un tableau de Matiere[].
 * Gestion manuelle de la memoire (pas de Collections).
 */
public class Etudiant extends Personne {
    private Matiere[] matieres;
    private int nbMatieres;

    public Etudiant(int id, String nom, String prenom, int maxMatieres) {
        super(id, nom, prenom);
        this.matieres = new Matiere[maxMatieres];
        this.nbMatieres = 0;
    }

    @Override
    public String decrireRole() {
        return "Etudiant(e) en GT a ENET'Com";
    }

    // --- Getters ---
    public Matiere[] getMatieres() { return matieres; }
    public int getNbMatieres() { return nbMatieres; }
    public int getMaxMatieres() { return matieres.length; }

    /**
     * Recherche une matiere par son nom (insensible a la casse).
     */
    public Matiere getMatiereByNom(String nom) {
        for (int i = 0; i < nbMatieres; i++) {
            if (matieres[i].getNom().equalsIgnoreCase(nom)) {
                return matieres[i];
            }
        }
        return null;
    }

    /**
     * Ajoute une matiere. Redimensionne le tableau si necessaire.
     */
    public void ajouterMatiere(Matiere m) {
        if (nbMatieres >= matieres.length) {
            // Redimensionnement manuel du tableau (x2)
            Matiere[] nouveau = new Matiere[matieres.length * 2];
            for (int i = 0; i < nbMatieres; i++) nouveau[i] = matieres[i];
            matieres = nouveau;
        }
        matieres[nbMatieres++] = m;
    }

    /**
     * Calcule la moyenne generale ponderee par les coefficients.
     */
    public double getMoyenneGenerale() {
        double sommeNotes = 0;
        double sommeCoeffs = 0;
        for (int i = 0; i < nbMatieres; i++) {
            sommeNotes += matieres[i].getMoyenneMatiere() * matieres[i].getCoefficient();
            sommeCoeffs += matieres[i].getCoefficient();
        }
        if (sommeCoeffs == 0) return 0;
        return sommeNotes / sommeCoeffs;
    }

    /**
     * Retourne la mention de l'etudiant selon sa moyenne generale.
     */
    public String getMention() {
        return Constantes.getMention(getMoyenneGenerale());
    }

    /**
     * Retourne true si l'etudiant est admis (moyenne >= seuil).
     */
    public boolean estAdmis() {
        return getMoyenneGenerale() >= Constantes.SEUIL_ADMISSION;
    }

    /**
     * Compte le nombre de matieres ou l'etudiant est elimine.
     */
    public int getNbMatieresEliminees() {
        int count = 0;
        for (int i = 0; i < nbMatieres; i++) {
            if (matieres[i].estElimine()) count++;
        }
        return count;
    }

    /**
     * Affiche les matieres disponibles pour cet etudiant.
     */
    public void afficherMatieres() {
        if (nbMatieres == 0) {
            System.out.println("Aucune matiere.");
            return;
        }
        System.out.println("Matieres de " + getNom() + " " + getPrenom() + " :");
        for (int i = 0; i < nbMatieres; i++) {
            System.out.printf("  %d. %s (UE: %s, Coeff: %.1f)\n",
                    (i + 1), matieres[i].getNom(), matieres[i].getNomUE(), matieres[i].getCoefficient());
        }
    }

    /**
     * Affiche les moyennes regroupees par Unite d'Enseignement (UE).
     */
    public void afficherMoyennesParUE() {
        // Collecte des UE uniques (sans Collections !)
        String[] ues = new String[nbMatieres];
        int nbUes = 0;
        for (int i = 0; i < nbMatieres; i++) {
            String currUE = matieres[i].getNomUE();
            boolean existe = false;
            for (int j = 0; j < nbUes; j++) {
                if (ues[j].equals(currUE)) { existe = true; break; }
            }
            if (!existe) { ues[nbUes++] = currUE; }
        }

        System.out.println("--- Moyennes par Unite d'Enseignement ---");
        for (int i = 0; i < nbUes; i++) {
            double sommeNotes = 0, sommeCoeffs = 0;
            for (int j = 0; j < nbMatieres; j++) {
                if (matieres[j].getNomUE().equals(ues[i])) {
                    sommeNotes += matieres[j].getMoyenneMatiere() * matieres[j].getCoefficient();
                    sommeCoeffs += matieres[j].getCoefficient();
                }
            }
            double moyUE = (sommeCoeffs == 0) ? 0 : sommeNotes / sommeCoeffs;
            System.out.printf("UE [%-20s] : %.2f / 20\n", ues[i], moyUE);
        }
    }
}
