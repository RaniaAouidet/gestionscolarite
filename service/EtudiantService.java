package gestionscolarite.service;

import gestionscolarite.model.*;
import gestionscolarite.util.Constantes;
import gestionscolarite.util.ConsoleUtil;

/**
 * Service pour la gestion des etudiants : CRUD, bulletins, statistiques, classement.
 */
public class EtudiantService {
    private Groupe promoGT;
    private ProfesseurService profService;
    private AnnuaireService annuaireService;
    private ProgrammeService programmeService; // Reference au service programme

    public EtudiantService(Groupe promoGT, ProfesseurService profService, AnnuaireService annuaireService) {
        this.promoGT = promoGT;
        this.profService = profService;
        this.annuaireService = annuaireService;
    }

    // --- Setter pour le programme (injection apres creation) ---
    public void setProgrammeService(ProgrammeService ps) { this.programmeService = ps; }

    // --- Setter pour le groupe (utilise apres chargement fichier) ---
    public void setPromoGT(Groupe promoGT) { this.promoGT = promoGT; }
    public Groupe getPromoGT() { return promoGT; }

    /**
     * Ajout MANUEL d'un etudiant avec saisie complete de chaque matiere.
     * (Ancien mode — utile si le programme n'est pas configure)
     */
    public void ajouterEtudiant() {
        System.out.println("\n--- AJOUT D'UN ETUDIANT (Mode Manuel) ---");
        int id = ConsoleUtil.lireInt("ID : ");
        if (annuaireService.idExiste(id)) {
            System.out.println("Erreur: Cet ID existe deja dans l'annuaire !");
            return;
        }
        String nom = ConsoleUtil.lireTexteNonVide("Nom : ");
        String prenom = ConsoleUtil.lireTexteNonVide("Prenom : ");
        int maxMat = ConsoleUtil.lireInt("Nombre maximum de matieres : ", 1, 30);

        Etudiant e = new Etudiant(id, nom, prenom, maxMat);
        promoGT.ajouterEtudiant(e);
        annuaireService.ajouter(e);

        int nb = ConsoleUtil.lireInt("Combien de matieres voulez-vous ajouter ? ");
        for (int i = 0; i < nb; i++) {
            saisirMatiere(e, i + 1);
        }

        // Resume de l'etudiant ajoute
        System.out.println("\n-> Etudiant ajoute avec succes !");
        System.out.printf("   Resume: [%d] %s %s - %d matiere(s) enregistree(s)\n",
                e.getId(), e.getNom().toUpperCase(), e.getPrenom(), e.getNbMatieres());
    }

    /**
     * Inscription RAPIDE d'un etudiant via le programme d'etudes.
     * Cree automatiquement les matieres, demande seulement les notes et absences.
     */
    public void inscrireEtudiantAvecProgramme() {
        if (programmeService == null || !programmeService.estConfigure()) {
            System.out.println("\nLe programme d'etudes n'est pas encore configure !");
            System.out.println("Utilisez l'option 'Configurer le Programme' d'abord,");
            System.out.println("ou utilisez l'option 1 pour l'ajout manuel.");
            return;
        }

        System.out.println("\n--- INSCRIPTION RAPIDE (via Programme) ---");
        programmeService.getProgramme().afficher();

        int id = ConsoleUtil.lireInt("\nID : ");
        if (annuaireService.idExiste(id)) {
            System.out.println("Erreur: Cet ID existe deja dans l'annuaire !");
            return;
        }
        String nom = ConsoleUtil.lireTexteNonVide("Nom : ");
        String prenom = ConsoleUtil.lireTexteNonVide("Prenom : ");

        int nbMat = programmeService.getProgramme().getNbMatieres();
        Etudiant e = new Etudiant(id, nom, prenom, nbMat);

        // Inscrire au programme (cree les matieres automatiquement)
        programmeService.inscrireEtudiant(e);

        // Demander les notes
        System.out.println("\nVoulez-vous saisir les notes maintenant ?");
        System.out.println("1. Oui, saisir les notes");
        System.out.println("2. Non, les notes seront saisies plus tard");
        int choix = ConsoleUtil.lireInt("Choix : ", 1, 2);

        if (choix == 1) {
            programmeService.saisirNotesEtudiant(e);
        }

        promoGT.ajouterEtudiant(e);
        annuaireService.ajouter(e);

        System.out.println("\n-> Etudiant inscrit avec succes !");
        System.out.printf("   Resume: [%d] %s %s - %d matiere(s) du programme\n",
                e.getId(), e.getNom().toUpperCase(), e.getPrenom(), e.getNbMatieres());
        System.out.printf("   Mention provisoire : %s\n", e.getMention());
    }

    /**
     * Ajoute une matiere a un etudiant existant.
     */
    public void ajouterMatiereExistant() {
        int id = ConsoleUtil.lireInt("\nID de l'etudiant : ");
        int index = promoGT.trouverIndexEtudiant(id);
        if (index == -1) { System.out.println("Etudiant introuvable."); return; }
        Etudiant e = promoGT.getEtudiant(index);
        System.out.println("Ajout de matiere pour : " + e.getNom() + " " + e.getPrenom());
        saisirMatiere(e, e.getNbMatieres() + 1);
        System.out.println("-> Matiere ajoutee !");
    }

    /**
     * Saisie interactive d'une matiere (factorise le code duplique).
     */
    private void saisirMatiere(Etudiant e, int numero) {
        System.out.println("\n- Matiere " + numero + " -");
        String nomMat = ConsoleUtil.lireTexteNonVide("Nom de la matiere : ");
        String ue = ConsoleUtil.lireTexteNonVide("Nom de l'UE : ");
        double coeff = ConsoleUtil.lireDouble("Coefficient : ", 0.1, 10);
        double ds = ConsoleUtil.lireDouble("Note DS : ", 0, 20);
        double examen = ConsoleUtil.lireDouble("Note Examen : ", 0, 20);
        int abs = ConsoleUtil.lireInt("Nombre d'absences : ");

        profService.afficherProfesseurs();
        int idProf = ConsoleUtil.lireInt("ID du professeur pour cette matiere (0 si inconnu) : ");
        Professeur prof = profService.trouverProfesseur(idProf);

        e.ajouterMatiere(new Matiere(nomMat, ue, coeff, ds, examen, abs, prof));
    }

    /**
     * Modification des notes/absences d'une matiere, ou du nom/prenom.
     * Ameliore : affiche les matieres disponibles, permet de modifier nom/prenom.
     */
    public void modifierEtudiant() {
        int id = ConsoleUtil.lireInt("\nEntrez l'ID de l'etudiant a modifier : ");
        int index = promoGT.trouverIndexEtudiant(id);
        if (index == -1) { System.out.println("Etudiant introuvable."); return; }
        Etudiant e = promoGT.getEtudiant(index);
        System.out.println("Modification de : " + e.getNom() + " " + e.getPrenom());

        System.out.println("\nQue voulez-vous modifier ?");
        System.out.println("1. Nom / Prenom");
        System.out.println("2. Notes et absences d'une matiere");
        int choix = ConsoleUtil.lireInt("Choix : ", 1, 2);

        if (choix == 1) {
            String newNom = ConsoleUtil.lireTexteNonVide("Nouveau nom (" + e.getNom() + ") : ");
            String newPrenom = ConsoleUtil.lireTexteNonVide("Nouveau prenom (" + e.getPrenom() + ") : ");
            e.setNom(newNom);
            e.setPrenom(newPrenom);
            System.out.println("-> Nom/Prenom modifies !");
        } else {
            // Afficher les matieres disponibles
            e.afficherMatieres();
            String nomMatiere = ConsoleUtil.lireTexteNonVide("Nom de la matiere a modifier : ");
            Matiere m = e.getMatiereByNom(nomMatiere);
            if (m != null) {
                m.setNoteDS(ConsoleUtil.lireDouble("Nouvelle note DS : ", 0, 20));
                m.setNoteExamen(ConsoleUtil.lireDouble("Nouvelle note Examen : ", 0, 20));
                m.setNbAbsences(ConsoleUtil.lireInt("Nouveau nombre d'absences : "));
                System.out.println("-> Modifications enregistrees !");
            } else {
                System.out.println("Matiere introuvable.");
            }
        }
    }

    /**
     * Supprime un etudiant du groupe et de l'annuaire.
     */
    public void supprimerEtudiant() {
        if (promoGT.getNbEtudiants() == 0) {
            System.out.println("\nAucun etudiant dans le groupe.");
            return;
        }
        // Afficher la liste
        System.out.println("\n--- ETUDIANTS DU GROUPE ---");
        for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
            Etudiant e = promoGT.getEtudiant(i);
            System.out.printf("[%d] %s %s\n", e.getId(), e.getNom(), e.getPrenom());
        }
        int id = ConsoleUtil.lireInt("ID de l'etudiant a supprimer : ");
        int index = promoGT.trouverIndexEtudiant(id);
        if (index == -1) { System.out.println("Etudiant introuvable."); return; }
        Etudiant e = promoGT.getEtudiant(index);

        if (ConsoleUtil.confirmer("Supprimer " + e.getNom() + " " + e.getPrenom() + " ?")) {
            promoGT.supprimerEtudiant(index);
            annuaireService.supprimer(id);
            System.out.println("-> Etudiant supprime !");
        }
    }

    /**
     * Affiche les bulletins. Ameliore : choix individuel/tous, mentions, compteur eliminations.
     */
    public void afficherBulletins() {
        if (promoGT.getNbEtudiants() == 0) {
            System.out.println("\nAucun etudiant dans le groupe.");
            return;
        }

        System.out.println("\n1. Afficher le bulletin d'un etudiant");
        System.out.println("2. Afficher tous les bulletins");
        int choix = ConsoleUtil.lireInt("Choix : ", 1, 2);

        if (choix == 1) {
            int id = ConsoleUtil.lireInt("ID de l'etudiant : ");
            int index = promoGT.trouverIndexEtudiant(id);
            if (index == -1) { System.out.println("Etudiant introuvable."); return; }
            afficherUnBulletin(promoGT.getEtudiant(index));
        } else {
            for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
                afficherUnBulletin(promoGT.getEtudiant(i));
            }
        }
    }

    /**
     * Affiche le bulletin detaille d'un seul etudiant avec mention et eliminations.
     */
    private void afficherUnBulletin(Etudiant e) {
        System.out.println("\n=======================================================================================");
        System.out.println("BULLETIN DE : " + e.getNom() + " " + e.getPrenom() + " (ID: " + e.getId() + ")");
        System.out.println("---------------------------------------------------------------------------------------");
        System.out.printf("%-15s | %-15s | %-20s | %-5s | %-7s | %-7s\n",
                "UE", "Matiere", "Enseignant", "Abs.", "Moy", "Statut");
        System.out.println("---------------------------------------------------------------------------------------");
        for (int j = 0; j < e.getNbMatieres(); j++) {
            Matiere m = e.getMatieres()[j];
            String profNom = (m.getEnseignant() != null) ? m.getEnseignant().getNom() : "Non assigne";
            String moyStr = m.estElimine() ? "0.00" : String.format("%.2f", m.getMoyenneMatiere());
            String statut = m.estElimine() ? "ELIMINE" : "OK";
            System.out.printf("%-15s | %-15s | %-20s | %-5d | %-7s | %-7s\n",
                    m.getNomUE(), m.getNom(), profNom, m.getNbAbsences(), moyStr, statut);
        }
        System.out.println("---------------------------------------------------------------------------------------");
        e.afficherMoyennesParUE();
        System.out.println("---------------------------------------------------------------------------------------");
        int nbElim = e.getNbMatieresEliminees();
        if (nbElim > 0) {
            System.out.printf("AVERTISSEMENT : Elimine(e) dans %d matiere(s) pour absences excessives !\n", nbElim);
        }
        System.out.printf("MOYENNE GENERALE : %.2f / 20\n", e.getMoyenneGenerale());
        System.out.printf("MENTION : %s | DECISION : %s\n",
                e.getMention(), e.estAdmis() ? "ADMIS(E)" : "AJOURNE(E)");
        System.out.println("=======================================================================================");
    }

    /**
     * Statistiques ameliorees : ecart-type, mediane, stats par UE, meilleur/pire etudiant.
     */
    public void afficherStatistiques() {
        int nbEtu = promoGT.getNbEtudiants();
        if (nbEtu == 0) { System.out.println("\nAucun etudiant."); return; }

        double max = 0, min = 20, somme = 0;
        int admis = 0;
        String nomMax = "", nomMin = "";
        double[] moyennes = new double[nbEtu];

        for (int i = 0; i < nbEtu; i++) {
            Etudiant e = promoGT.getEtudiant(i);
            double moy = e.getMoyenneGenerale();
            moyennes[i] = moy;
            somme += moy;
            if (moy > max) { max = moy; nomMax = e.getNom() + " " + e.getPrenom(); }
            if (moy < min) { min = moy; nomMin = e.getNom() + " " + e.getPrenom(); }
            if (moy >= Constantes.SEUIL_ADMISSION) admis++;
        }

        double moyenneGroupe = somme / nbEtu;

        // Ecart-type
        double sommeCarres = 0;
        for (int i = 0; i < nbEtu; i++) {
            sommeCarres += (moyennes[i] - moyenneGroupe) * (moyennes[i] - moyenneGroupe);
        }
        double ecartType = Math.sqrt(sommeCarres / nbEtu);

        // Mediane (tri du tableau de moyennes)
        double[] copie = new double[nbEtu];
        for (int i = 0; i < nbEtu; i++) copie[i] = moyennes[i];
        // Tri a bulles
        for (int i = 0; i < nbEtu - 1; i++) {
            for (int j = 0; j < nbEtu - i - 1; j++) {
                if (copie[j] > copie[j + 1]) {
                    double temp = copie[j]; copie[j] = copie[j + 1]; copie[j + 1] = temp;
                }
            }
        }
        double mediane = (nbEtu % 2 == 0) ? (copie[nbEtu / 2 - 1] + copie[nbEtu / 2]) / 2.0 : copie[nbEtu / 2];

        System.out.println("\n===== STATISTIQUES : " + promoGT.getNomGroupe() + " =====");
        System.out.printf("Nombre d'etudiants  : %d\n", nbEtu);
        System.out.printf("Moyenne du groupe   : %.2f / 20\n", moyenneGroupe);
        System.out.printf("Mediane             : %.2f / 20\n", mediane);
        System.out.printf("Ecart-type          : %.2f\n", ecartType);
        System.out.printf("Note maximale       : %.2f (%s)\n", max, nomMax);
        System.out.printf("Note minimale       : %.2f (%s)\n", min, nomMin);
        System.out.printf("Admis               : %d / %d (%.1f%%)\n", admis, nbEtu, ((double) admis / nbEtu * 100));
        System.out.printf("Ajournes            : %d / %d (%.1f%%)\n", (nbEtu - admis), nbEtu, ((double) (nbEtu - admis) / nbEtu * 100));

        // Statistiques par UE
        afficherStatistiquesParUE();
    }

    /**
     * Affiche la moyenne du groupe pour chaque UE.
     */
    private void afficherStatistiquesParUE() {
        // Collecter toutes les UE uniques de tous les etudiants
        String[] toutesUE = new String[100]; // taille max raisonnable
        int nbUE = 0;

        for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
            Etudiant e = promoGT.getEtudiant(i);
            for (int j = 0; j < e.getNbMatieres(); j++) {
                String ue = e.getMatieres()[j].getNomUE();
                boolean existe = false;
                for (int k = 0; k < nbUE; k++) {
                    if (toutesUE[k].equals(ue)) { existe = true; break; }
                }
                if (!existe && nbUE < toutesUE.length) { toutesUE[nbUE++] = ue; }
            }
        }

        if (nbUE > 0) {
            System.out.println("\n--- Moyennes du Groupe par UE ---");
            for (int u = 0; u < nbUE; u++) {
                double sommeUE = 0;
                int countUE = 0;
                for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
                    Etudiant e = promoGT.getEtudiant(i);
                    double sommeNotes = 0, sommeCoeffs = 0;
                    boolean aMatiere = false;
                    for (int j = 0; j < e.getNbMatieres(); j++) {
                        Matiere m = e.getMatieres()[j];
                        if (m.getNomUE().equals(toutesUE[u])) {
                            sommeNotes += m.getMoyenneMatiere() * m.getCoefficient();
                            sommeCoeffs += m.getCoefficient();
                            aMatiere = true;
                        }
                    }
                    if (aMatiere && sommeCoeffs > 0) {
                        sommeUE += sommeNotes / sommeCoeffs;
                        countUE++;
                    }
                }
                double moyGrpUE = (countUE > 0) ? sommeUE / countUE : 0;
                System.out.printf("UE [%-20s] : Moyenne groupe = %.2f / 20\n", toutesUE[u], moyGrpUE);
            }
        }
    }

    /**
     * Classement ameliore : avec mention et decision admis/ajourne.
     */
    public void afficherClassement() {
        int nbEtu = promoGT.getNbEtudiants();
        if (nbEtu == 0) { System.out.println("\nAucun etudiant."); return; }

        // Copie du tableau pour le tri (ne modifie pas l'original)
        Etudiant[] copie = new Etudiant[nbEtu];
        for (int i = 0; i < nbEtu; i++) copie[i] = promoGT.getEtudiant(i);

        // Tri a bulles decroissant
        for (int i = 0; i < nbEtu - 1; i++) {
            for (int j = 0; j < nbEtu - i - 1; j++) {
                if (copie[j].getMoyenneGenerale() < copie[j + 1].getMoyenneGenerale()) {
                    Etudiant temp = copie[j]; copie[j] = copie[j + 1]; copie[j + 1] = temp;
                }
            }
        }

        System.out.println("\n--- CLASSEMENT ---");
        System.out.printf("%-5s | %-15s %-15s | %-7s | %-12s | %-10s\n",
                "Rang", "Nom", "Prenom", "Moyenne", "Mention", "Decision");
        System.out.println("--------------------------------------------------------------------------");
        for (int i = 0; i < nbEtu; i++) {
            System.out.printf("%-5d | %-15s %-15s | %-7.2f | %-12s | %-10s\n",
                    (i + 1), copie[i].getNom(), copie[i].getPrenom(),
                    copie[i].getMoyenneGenerale(), copie[i].getMention(),
                    copie[i].estAdmis() ? "ADMIS(E)" : "AJOURNE(E)");
        }
    }
}
