package gestionscolarite.service;

import gestionscolarite.model.PersonnelAdministratif;
import gestionscolarite.util.Constantes;
import gestionscolarite.util.ConsoleUtil;

/**
 * Service CRUD pour la gestion du personnel administratif.
 */
public class AdminService {
    private PersonnelAdministratif[] administration;
    private int nbAdmins;
    private AnnuaireService annuaireService;

    public AdminService(AnnuaireService annuaireService) {
        this.administration = new PersonnelAdministratif[Constantes.CAPACITE_INITIALE];
        this.nbAdmins = 0;
        this.annuaireService = annuaireService;
    }

    /**
     * Ajoute un admin (utilise par genererDonneesTest et chargerDonnees).
     */
    public void ajouterAdmin(PersonnelAdministratif a) {
        if (nbAdmins >= administration.length) {
            PersonnelAdministratif[] nouveau = new PersonnelAdministratif[administration.length * 2];
            for (int i = 0; i < nbAdmins; i++) nouveau[i] = administration[i];
            administration = nouveau;
        }
        administration[nbAdmins++] = a;
        annuaireService.ajouter(a);
    }

    /**
     * Ajout interactif avec validation d'ID unique.
     */
    public void ajouterAdminInteractif() {
        System.out.println("\n--- AJOUT PERSONNEL ADMINISTRATIF ---");
        int id = ConsoleUtil.lireInt("ID : ");
        if (annuaireService.idExiste(id)) {
            System.out.println("Erreur: Cet ID existe deja dans l'annuaire !");
            return;
        }
        String nom = ConsoleUtil.lireTexte("Nom : ");
        String prenom = ConsoleUtil.lireTexte("Prenom : ");
        String poste = ConsoleUtil.lireTexte("Poste (ex: Directeur) : ");
        String bureau = ConsoleUtil.lireTexte("Bureau : ");

        PersonnelAdministratif a = new PersonnelAdministratif(id, nom, prenom, poste, bureau);
        ajouterAdmin(a);
        System.out.println("-> Membre de l'administration ajoute !");
    }

    /**
     * Suppression interactive avec confirmation.
     */
    public void supprimerAdmin() {
        afficherAdmins();
        if (nbAdmins == 0) return;
        int id = ConsoleUtil.lireInt("ID du personnel a supprimer : ");
        if (ConsoleUtil.confirmer("Confirmer la suppression ?")) {
            for (int i = 0; i < nbAdmins; i++) {
                if (administration[i].getId() == id) {
                    annuaireService.supprimer(id);
                    for (int j = i; j < nbAdmins - 1; j++) {
                        administration[j] = administration[j + 1];
                    }
                    administration[nbAdmins - 1] = null;
                    nbAdmins--;
                    System.out.println("-> Personnel administratif supprime !");
                    return;
                }
            }
            System.out.println("Personnel introuvable.");
        }
    }

    public void afficherAdmins() {
        if (nbAdmins == 0) {
            System.out.println("Aucun personnel administratif enregistre.");
            return;
        }
        System.out.println("Liste du personnel administratif :");
        for (int i = 0; i < nbAdmins; i++) administration[i].afficherDetails();
    }

    // --- Accesseurs pour FichierService ---
    public PersonnelAdministratif[] getAdministration() { return administration; }
    public int getNbAdmins() { return nbAdmins; }

    /**
     * Reinitialise le tableau (utilise lors du chargement de fichier).
     */
    public void reinitialiser(int capacite) {
        this.administration = new PersonnelAdministratif[Math.max(capacite, Constantes.CAPACITE_INITIALE)];
        this.nbAdmins = 0;
    }
}
