package gestionscolarite.service;

import gestionscolarite.model.*;
import gestionscolarite.util.Constantes;

/**
 * Gere l'annuaire global (Personne[]) pour la recherche polymorphe.
 * Permet de rechercher etudiants, professeurs et admins dans un seul tableau.
 */
public class AnnuaireService {
    private Personne[] annuaireGlobal;
    private int nbAnnuaire;

    public AnnuaireService() {
        this.annuaireGlobal = new Personne[Constantes.CAPACITE_INITIALE];
        this.nbAnnuaire = 0;
    }

    /**
     * Ajoute une personne a l'annuaire. Redimensionne si necessaire.
     */
    public void ajouter(Personne p) {
        if (nbAnnuaire >= annuaireGlobal.length) {
            Personne[] nouveau = new Personne[annuaireGlobal.length * 2];
            for (int i = 0; i < nbAnnuaire; i++) nouveau[i] = annuaireGlobal[i];
            annuaireGlobal = nouveau;
        }
        annuaireGlobal[nbAnnuaire++] = p;
    }

    /**
     * Supprime une personne de l'annuaire par son ID.
     */
    public void supprimer(int id) {
        for (int i = 0; i < nbAnnuaire; i++) {
            if (annuaireGlobal[i].getId() == id) {
                for (int j = i; j < nbAnnuaire - 1; j++) {
                    annuaireGlobal[j] = annuaireGlobal[j + 1];
                }
                annuaireGlobal[nbAnnuaire - 1] = null;
                nbAnnuaire--;
                return;
            }
        }
    }

    /**
     * Verifie si un ID existe deja dans l'annuaire (anti-doublons).
     */
    public boolean idExiste(int id) {
        for (int i = 0; i < nbAnnuaire; i++) {
            if (annuaireGlobal[i].getId() == id) return true;
        }
        return false;
    }

    /**
     * Recherche PARTIELLE par nom, prenom ou ID.
     * Ex: "Tra" trouvera "Trabelsi". Recherche aussi par ID exact.
     */
    public Personne[] rechercher(String query) {
        Personne[] resultats = new Personne[nbAnnuaire];
        int nbResultats = 0;
        String queryLower = query.toLowerCase();

        for (int i = 0; i < nbAnnuaire; i++) {
            boolean match = false;
            // Recherche par ID exact
            if (String.valueOf(annuaireGlobal[i].getId()).equals(query)) {
                match = true;
            }
            // Recherche partielle par nom (contient)
            if (annuaireGlobal[i].getNom().toLowerCase().contains(queryLower)) {
                match = true;
            }
            // Recherche partielle par prenom (contient)
            if (annuaireGlobal[i].getPrenom().toLowerCase().contains(queryLower)) {
                match = true;
            }
            if (match) {
                resultats[nbResultats++] = annuaireGlobal[i];
            }
        }
        // Retourner un tableau de taille exacte
        Personne[] trimmed = new Personne[nbResultats];
        for (int i = 0; i < nbResultats; i++) trimmed[i] = resultats[i];
        return trimmed;
    }

    /**
     * Retourne le type lisible d'une Personne (pour affichage).
     */
    public static String getTypePersonne(Personne p) {
        if (p instanceof Etudiant) return "Etudiant";
        if (p instanceof Professeur) return "Professeur";
        if (p instanceof PersonnelAdministratif) return "Admin";
        return "Inconnu";
    }

    /**
     * Reinitialise l'annuaire (utilise lors du chargement de fichier).
     */
    public void reinitialiser() {
        this.annuaireGlobal = new Personne[Constantes.CAPACITE_INITIALE];
        this.nbAnnuaire = 0;
    }

    public int getNbAnnuaire() { return nbAnnuaire; }
}
