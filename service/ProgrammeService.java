package gestionscolarite.service;

import gestionscolarite.model.*;
import gestionscolarite.util.Constantes;
import gestionscolarite.util.ConsoleUtil;

/**
 * Service pour la gestion du programme d'etudes (curriculum).
 * Permet de definir les matieres communes a tous les etudiants.
 */
public class ProgrammeService {
    private Programme programme;
    private ProfesseurService profService;

    public ProgrammeService(ProfesseurService profService) {
        this.programme = new Programme(Constantes.NOM_PROMOTION, Constantes.CAPACITE_INITIALE);
        this.profService = profService;
    }

    public Programme getProgramme() { return programme; }
    public void setProgramme(Programme programme) { this.programme = programme; }

    /**
     * Verifie si le programme a des matieres definies.
     */
    public boolean estConfigure() {
        return programme.getNbMatieres() > 0;
    }

    /**
     * Menu interactif de configuration du programme.
     */
    public void configurerProgramme() {
        int choix = -1;
        do {
            System.out.println("\n--- CONFIGURATION DU PROGRAMME : " + programme.getNomProgramme() + " ---");
            programme.afficher();
            System.out.println("\n1. Ajouter une matiere au programme");
            System.out.println("2. Supprimer une matiere du programme");
            System.out.println("3. Afficher le programme complet");
            System.out.println("0. Retour au menu principal");
            choix = ConsoleUtil.lireInt("Choix : ");

            switch (choix) {
                case 1: ajouterMatiereAuProgramme(); break;
                case 2: supprimerMatiereDuProgramme(); break;
                case 3: programme.afficher(); break;
                case 0: break;
                default: System.out.println("Choix invalide.");
            }
        } while (choix != 0);
    }

    /**
     * Ajoute une matiere au programme de maniere interactive.
     */
    private void ajouterMatiereAuProgramme() {
        String nom = ConsoleUtil.lireTexteNonVide("Nom de la matiere : ");
        // Verifier si elle existe deja
        if (programme.trouverIndexMatiere(nom) >= 0) {
            System.out.println("Cette matiere existe deja dans le programme !");
            return;
        }
        String ue = ConsoleUtil.lireTexteNonVide("Nom de l'UE : ");
        double coeff = ConsoleUtil.lireDouble("Coefficient : ", 0.1, 10);

        profService.afficherProfesseurs();
        int idProf = ConsoleUtil.lireInt("ID du professeur (0 si pas encore assigne) : ");
        Professeur prof = profService.trouverProfesseur(idProf);

        programme.ajouterMatiere(new MatiereDefinition(nom, ue, coeff, prof));
        System.out.println("-> Matiere '" + nom + "' ajoutee au programme !");
    }

    /**
     * Supprime une matiere du programme.
     */
    private void supprimerMatiereDuProgramme() {
        if (programme.getNbMatieres() == 0) {
            System.out.println("Le programme est vide.");
            return;
        }
        programme.afficher();
        String nom = ConsoleUtil.lireTexteNonVide("Nom de la matiere a supprimer : ");
        int index = programme.trouverIndexMatiere(nom);
        if (index >= 0) {
            if (ConsoleUtil.confirmer("Supprimer '" + nom + "' du programme ?")) {
                programme.supprimerMatiere(index);
                System.out.println("-> Matiere supprimee du programme !");
            }
        } else {
            System.out.println("Matiere introuvable dans le programme.");
        }
    }

    /**
     * Inscrit un etudiant au programme (cree les Matiere a partir des definitions).
     * Retourne true si l'inscription a reussi.
     */
    public boolean inscrireEtudiant(Etudiant e) {
        if (!estConfigure()) {
            System.out.println("ERREUR: Le programme n'est pas encore configure !");
            System.out.println("Utilisez l'option 'Configurer le Programme' d'abord.");
            return false;
        }

        // Creer les matieres de l'etudiant a partir du programme
        for (int i = 0; i < programme.getNbMatieres(); i++) {
            MatiereDefinition def = programme.getMatiere(i);
            e.ajouterMatiere(new Matiere(def));
        }
        return true;
    }

    /**
     * Saisie rapide des notes pour un etudiant inscrit au programme.
     * Affiche chaque matiere et demande seulement DS, Examen, Absences.
     */
    public void saisirNotesEtudiant(Etudiant e) {
        System.out.println("\nSaisie des notes pour " + e.getNom() + " " + e.getPrenom() + " :");
        System.out.println("(Pour chaque matiere: Note DS, Note Examen, Absences)");
        System.out.println("---");

        for (int i = 0; i < e.getNbMatieres(); i++) {
            Matiere m = e.getMatieres()[i];
            String profNom = (m.getEnseignant() != null) ? m.getEnseignant().getNom() : "?";
            System.out.printf("\n  %s (UE: %s, Prof: %s, Coeff: %.1f)\n",
                    m.getNom(), m.getNomUE(), profNom, m.getCoefficient());
            m.setNoteDS(ConsoleUtil.lireDouble("    Note DS : ", 0, 20));
            m.setNoteExamen(ConsoleUtil.lireDouble("    Note Examen : ", 0, 20));
            m.setNbAbsences(ConsoleUtil.lireInt("    Absences : "));
        }
    }

    /**
     * Saisie en lot : un professeur entre les notes d'une matiere pour TOUS les etudiants.
     */
    public void saisirNotesParMatiere(Groupe promoGT) {
        if (!estConfigure()) {
            System.out.println("Le programme n'est pas configure.");
            return;
        }
        if (promoGT.getNbEtudiants() == 0) {
            System.out.println("Aucun etudiant dans le groupe.");
            return;
        }

        // Afficher les matieres du programme
        programme.afficher();
        String nomMatiere = ConsoleUtil.lireTexteNonVide("\nNom de la matiere pour la saisie en lot : ");

        // Verifier que la matiere existe dans le programme
        if (programme.trouverIndexMatiere(nomMatiere) < 0) {
            System.out.println("Matiere introuvable dans le programme.");
            return;
        }

        System.out.println("\n--- FEUILLE DE NOTES : " + nomMatiere + " ---");
        System.out.printf("%-5s | %-15s %-15s | %-7s | %-7s | %-5s\n",
                "ID", "Nom", "Prenom", "DS", "Examen", "Abs.");
        System.out.println("--------------------------------------------------------------");

        for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
            Etudiant e = promoGT.getEtudiant(i);
            Matiere m = e.getMatiereByNom(nomMatiere);
            if (m != null) {
                System.out.printf("\n[%d] %s %s :\n", e.getId(), e.getNom(), e.getPrenom());
                m.setNoteDS(ConsoleUtil.lireDouble("  Note DS : ", 0, 20));
                m.setNoteExamen(ConsoleUtil.lireDouble("  Note Examen : ", 0, 20));
                m.setNbAbsences(ConsoleUtil.lireInt("  Absences : "));
            }
        }
        System.out.println("\n-> Notes de '" + nomMatiere + "' saisies pour tous les etudiants !");
    }
}
