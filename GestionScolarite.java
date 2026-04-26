package gestionscolarite;

import gestionscolarite.model.*;
import gestionscolarite.service.*;
import gestionscolarite.util.*;

/**
 * Classe principale du systeme de Gestion Scolaire - ENET'Com Sfax (GT).
 * 
 * Architecture :
 * - Interface : Affichable
 * - Classe Abstraite : Personne (implements Affichable)
 * - Heritage : Etudiant, Professeur, PersonnelAdministratif extends Personne
 * - Composition : Groupe contient Etudiant[], Etudiant contient Matiere[]
 * - Association : Matiere reference un Professeur (enseignant)
 * - Polymorphisme : AnnuaireService stocke des Personne[] pour recherche globale
 * - Programme : MatiereDefinition[] definit le curriculum commun
 * 
 * AUCUNE Collection Java utilisee - uniquement des tableaux statiques avec
 * gestion manuelle de la memoire (redimensionnement x2).
 */
public class GestionScolarite {

    // --- Services ---
    static AnnuaireService annuaireService = new AnnuaireService();
    static ProfesseurService profService = new ProfesseurService(annuaireService);
    static AdminService adminService = new AdminService(annuaireService);
    static Groupe promoGT = new Groupe(Constantes.NOM_PROMOTION, Constantes.CAPACITE_INITIALE);
    static EtudiantService etudiantService = new EtudiantService(promoGT, profService, annuaireService);
    static ProgrammeService programmeService = new ProgrammeService(profService);

    // Flag pour empecher la generation de donnees test en double
    static boolean donneesTestGenerees = false;

    public static void main(String[] args) {
        // Injection du ProgrammeService dans EtudiantService
        etudiantService.setProgrammeService(programmeService);

        int choix = -1;
        do {
            afficherMenu();
            choix = ConsoleUtil.lireInt("Veuillez choisir une option : ");
            traiterChoix(choix);
        } while (choix != 0);

        System.out.println("Fin du programme. Bon courage pour votre soutenance !");
    }

    public static void afficherMenu() {
        System.out.println("\n=======================================================");
        System.out.println("      GESTION UNIVERSITAIRE - ENET'COM SFAX (GT)       ");
        System.out.println("=======================================================");
        System.out.println("--- Gestion des Personnes ---");
        System.out.println(" 1. Ajouter un etudiant (saisie manuelle)");
        System.out.println(" 2. Inscrire un etudiant (via le programme d'etudes)");
        System.out.println(" 3. Ajouter un professeur");
        System.out.println(" 4. Ajouter un membre de l'administration");
        System.out.println("--- Consultation ---");
        System.out.println(" 5. Recherche Globale dans l'Annuaire (Polymorphisme)");
        System.out.println(" 6. Afficher les bulletins (absences/eliminations/mentions)");
        System.out.println(" 7. Statistiques du groupe (ecart-type, mediane, par UE)");
        System.out.println(" 8. Afficher le classement des etudiants (Tri)");
        System.out.println("--- Modification ---");
        System.out.println(" 9. Modifier les informations d'un etudiant");
        System.out.println("10. Ajouter une matiere a un etudiant existant");
        System.out.println("11. Supprimer un etudiant / professeur / admin");
        System.out.println("--- Programme d'Etudes ---");
        System.out.println("12. Configurer le Programme d'Etudes (matieres du GT)");
        System.out.println("13. Saisie des notes par matiere (mode feuille de notes)");
        System.out.println("--- Fichiers ---");
        System.out.println("14. Sauvegarder les donnees");
        System.out.println("15. Charger les donnees");
        System.out.println("--- Test ---");
        System.out.println("16. Generer l'environnement de test complet");
        System.out.println(" 0. Quitter");
    }

    public static void traiterChoix(int choix) {
        switch (choix) {
            case 1:  etudiantService.ajouterEtudiant(); break;
            case 2:  etudiantService.inscrireEtudiantAvecProgramme(); break;
            case 3:  profService.ajouterProfesseurInteractif(); break;
            case 4:  adminService.ajouterAdminInteractif(); break;
            case 5:  rechercheGlobale(); break;
            case 6:  etudiantService.afficherBulletins(); break;
            case 7:  etudiantService.afficherStatistiques(); break;
            case 8:  etudiantService.afficherClassement(); break;
            case 9:  etudiantService.modifierEtudiant(); break;
            case 10: etudiantService.ajouterMatiereExistant(); break;
            case 11: menuSuppression(); break;
            case 12: programmeService.configurerProgramme(); break;
            case 13: programmeService.saisirNotesParMatiere(etudiantService.getPromoGT()); break;
            case 14: FichierService.sauvegarderDonnees(profService, adminService, etudiantService, programmeService); break;
            case 15: chargerDonnees(); break;
            case 16: genererDonneesTest(); break;
            case 0:  break;
            default: System.out.println("Choix invalide !");
        }
    }

    /**
     * Sous-menu de suppression (regroupe les 3 types).
     */
    public static void menuSuppression() {
        System.out.println("\n--- SUPPRESSION ---");
        System.out.println("1. Supprimer un etudiant");
        System.out.println("2. Supprimer un professeur");
        System.out.println("3. Supprimer un personnel administratif");
        System.out.println("0. Retour");
        int choix = ConsoleUtil.lireInt("Choix : ");
        switch (choix) {
            case 1: etudiantService.supprimerEtudiant(); break;
            case 2: profService.supprimerProfesseur(); break;
            case 3: adminService.supprimerAdmin(); break;
            case 0: break;
            default: System.out.println("Choix invalide.");
        }
    }

    /**
     * Recherche polymorphe amelioree : partielle + affiche le type de chaque resultat.
     */
    public static void rechercheGlobale() {
        String query = ConsoleUtil.lireTexte("\nRecherche (nom, prenom ou ID — partielle supportee) : ");
        Personne[] resultats = annuaireService.rechercher(query);

        System.out.println("\n--- RESULTATS DE RECHERCHE ---");
        if (resultats.length == 0) {
            System.out.println("Aucune personne trouvee.");
        } else {
            for (int i = 0; i < resultats.length; i++) {
                System.out.printf("[%s] ", AnnuaireService.getTypePersonne(resultats[i]));
                resultats[i].afficherDetails();
            }
            System.out.println("(" + resultats.length + " resultat(s) trouve(s))");
        }
    }

    /**
     * Charge les donnees et met a jour la reference du groupe dans EtudiantService.
     */
    public static void chargerDonnees() {
        FichierService.chargerDonnees(profService, adminService, etudiantService, annuaireService, programmeService);
    }

    /**
     * Genere un jeu de donnees de test complet.
     * Configure le programme, puis inscrit les etudiants via le programme.
     */
    public static void genererDonneesTest() {
        if (donneesTestGenerees) {
            System.out.println("Les donnees de test ont deja ete generees !");
            return;
        }

        // === Administration (2 admins) ===
        PersonnelAdministratif a1 = new PersonnelAdministratif(1, "Chaari", "Lotfi", "Directeur", "Direction 1");
        PersonnelAdministratif a2 = new PersonnelAdministratif(2, "Bouaziz", "Sonia", "Secretaire Generale", "Bureau SG");
        adminService.ajouterAdmin(a1);
        adminService.ajouterAdmin(a2);

        // === Professeurs (3 profs) ===
        Professeur p1 = new Professeur(101, "Gargouri", "Hassan", "Informatique", "Java");
        Professeur p2 = new Professeur(102, "Kammoun", "Sami", "Telecommunications", "Signal");
        Professeur p3 = new Professeur(103, "Belaid", "Nadia", "Mathematiques", "Analyse");
        profService.ajouterProfesseur(p1);
        profService.ajouterProfesseur(p2);
        profService.ajouterProfesseur(p3);

        // === Configurer le Programme d'Etudes ===
        Programme prog = programmeService.getProgramme();
        prog.ajouterMatiere(new MatiereDefinition("Java", "Informatique", 3, p1));
        prog.ajouterMatiere(new MatiereDefinition("Reseaux", "Informatique", 2, p1));
        prog.ajouterMatiere(new MatiereDefinition("Signal", "Telecommunications", 3, p2));
        prog.ajouterMatiere(new MatiereDefinition("Electronique", "Telecommunications", 2, p2));
        prog.ajouterMatiere(new MatiereDefinition("Analyse", "Mathematiques", 2, p3));
        prog.ajouterMatiere(new MatiereDefinition("Algebre", "Mathematiques", 2, p3));

        // === Etudiants (6 etudiants inscrits via le programme) ===
        // Les donnees de notes simulent des cas varies

        Etudiant e1 = creerEtudiantTest(2001, "Trabelsi", "Youssef",
                new double[]{14,16, 12,13, 10,11, 9,10, 12,13, 11,12},
                new int[]{0, 1, 4, 0, 1, 0});  // elimine en Signal (4 abs)

        Etudiant e2 = creerEtudiantTest(2002, "Khemiri", "Fatma",
                new double[]{18,19, 17,18, 15,16, 16,17, 17,18, 16,17},
                new int[]{1, 0, 0, 0, 0, 0});  // Tres Bien

        Etudiant e3 = creerEtudiantTest(2003, "Mansouri", "Ahmed",
                new double[]{13,15, 14,13, 14,14, 13,14, 15,14, 14,13},
                new int[]{0, 0, 2, 0, 0, 1});  // Bien

        Etudiant e4 = creerEtudiantTest(2004, "Ben Ali", "Mariem",
                new double[]{11,13, 10,11, 12,12, 11,12, 10,11, 11,10},
                new int[]{1, 2, 0, 1, 2, 0});  // Assez Bien

        Etudiant e5 = creerEtudiantTest(2005, "Souissi", "Karim",
                new double[]{9,11, 8,10, 10,10, 9,10, 8,10, 9,9},
                new int[]{3, 1, 1, 2, 0, 3});  // Passable

        Etudiant e6 = creerEtudiantTest(2006, "Haddad", "Ines",
                new double[]{6,8, 5,6, 5,7, 4,5, 7,6, 5,4},
                new int[]{2, 3, 5, 2, 3, 1});  // Ajournee, eliminee en Signal

        donneesTestGenerees = true;
        System.out.println("\n-> Environnement ENET'Com COMPLET genere !");
        System.out.println("   - 2 administrateurs");
        System.out.println("   - 3 professeurs");
        System.out.println("   - Programme : 6 matieres dans 3 UEs");
        System.out.println("   - 6 etudiants (Tres Bien, Bien, Assez Bien, Passable, Elimine, Ajourne)");
    }

    /**
     * Methode utilitaire pour creer un etudiant de test rapidement.
     * notes = {ds1,ex1, ds2,ex2, ...} pour chaque matiere du programme.
     * absences = {abs1, abs2, ...} pour chaque matiere.
     */
    private static Etudiant creerEtudiantTest(int id, String nom, String prenom,
                                               double[] notes, int[] absences) {
        Programme prog = programmeService.getProgramme();
        Etudiant e = new Etudiant(id, nom, prenom, prog.getNbMatieres());
        programmeService.inscrireEtudiant(e);

        for (int i = 0; i < e.getNbMatieres() && i < absences.length; i++) {
            Matiere m = e.getMatieres()[i];
            m.setNoteDS(notes[i * 2]);
            m.setNoteExamen(notes[i * 2 + 1]);
            m.setNbAbsences(absences[i]);
        }

        etudiantService.getPromoGT().ajouterEtudiant(e);
        annuaireService.ajouter(e);
        return e;
    }
}
