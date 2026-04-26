package gestionscolarite.service;

import gestionscolarite.model.Professeur;
import gestionscolarite.util.Constantes;
import gestionscolarite.util.ConsoleUtil;

/**
 * Service CRUD pour la gestion des professeurs.
 * Gere le tableau corpsEnseignant[] avec redimensionnement manuel.
 */
public class ProfesseurService {
    private Professeur[] corpsEnseignant;
    private int nbProfesseurs;
    private AnnuaireService annuaireService;

    public ProfesseurService(AnnuaireService annuaireService) {
        this.corpsEnseignant = new Professeur[Constantes.CAPACITE_INITIALE];
        this.nbProfesseurs = 0;
        this.annuaireService = annuaireService;
    }

    /**
     * Ajoute un professeur (utilise par genererDonneesTest et chargerDonnees).
     */
    public void ajouterProfesseur(Professeur p) {
        if (nbProfesseurs >= corpsEnseignant.length) {
            Professeur[] nouveau = new Professeur[corpsEnseignant.length * 2];
            for (int i = 0; i < nbProfesseurs; i++) nouveau[i] = corpsEnseignant[i];
            corpsEnseignant = nouveau;
        }
        corpsEnseignant[nbProfesseurs++] = p;
        annuaireService.ajouter(p);
    }

    /**
     * Ajout interactif avec validation d'ID unique.
     */
    public void ajouterProfesseurInteractif() {
        System.out.println("\n--- AJOUT D'UN PROFESSEUR ---");
        int id = ConsoleUtil.lireInt("ID : ");
        if (annuaireService.idExiste(id)) {
            System.out.println("Erreur: Cet ID existe deja dans l'annuaire !");
            return;
        }
        String nom = ConsoleUtil.lireTexte("Nom : ");
        String prenom = ConsoleUtil.lireTexte("Prenom : ");
        String departement = ConsoleUtil.lireTexte("Departement : ");
        String specialite = ConsoleUtil.lireTexte("Specialite : ");

        Professeur p = new Professeur(id, nom, prenom, departement, specialite);
        ajouterProfesseur(p);
        System.out.println("-> Professeur ajoute !");
    }

    /**
     * Suppression interactive avec confirmation.
     */
    public void supprimerProfesseur() {
        afficherProfesseurs();
        if (nbProfesseurs == 0) return;
        int id = ConsoleUtil.lireInt("ID du professeur a supprimer : ");
        if (ConsoleUtil.confirmer("Confirmer la suppression ?")) {
            for (int i = 0; i < nbProfesseurs; i++) {
                if (corpsEnseignant[i].getId() == id) {
                    annuaireService.supprimer(id);
                    for (int j = i; j < nbProfesseurs - 1; j++) {
                        corpsEnseignant[j] = corpsEnseignant[j + 1];
                    }
                    corpsEnseignant[nbProfesseurs - 1] = null;
                    nbProfesseurs--;
                    System.out.println("-> Professeur supprime !");
                    return;
                }
            }
            System.out.println("Professeur introuvable.");
        }
    }

    public void afficherProfesseurs() {
        if (nbProfesseurs == 0) {
            System.out.println("Aucun professeur enregistre.");
            return;
        }
        System.out.println("Liste des professeurs disponibles :");
        for (int i = 0; i < nbProfesseurs; i++) corpsEnseignant[i].afficherDetails();
    }

    public Professeur trouverProfesseur(int id) {
        for (int i = 0; i < nbProfesseurs; i++) {
            if (corpsEnseignant[i].getId() == id) return corpsEnseignant[i];
        }
        return null;
    }

    // --- Accesseurs pour FichierService ---
    public Professeur[] getCorpsEnseignant() { return corpsEnseignant; }
    public int getNbProfesseurs() { return nbProfesseurs; }

    /**
     * Reinitialise le tableau (utilise lors du chargement de fichier).
     */
    public void reinitialiser(int capacite) {
        this.corpsEnseignant = new Professeur[Math.max(capacite, Constantes.CAPACITE_INITIALE)];
        this.nbProfesseurs = 0;
    }
}
