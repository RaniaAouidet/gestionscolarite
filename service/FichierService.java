package gestionscolarite.service;

import gestionscolarite.model.*;
import gestionscolarite.util.Constantes;
import gestionscolarite.util.ConsoleUtil;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Service de persistance : sauvegarde et chargement des donnees depuis un fichier texte.
 * Sauvegarde : Programme + Professeurs + Admins + Etudiants.
 */
public class FichierService {

    /**
     * Sauvegarde toutes les donnees dans le fichier texte.
     */
    public static void sauvegarderDonnees(ProfesseurService profService,
                                           AdminService adminService,
                                           EtudiantService etudiantService,
                                           ProgrammeService programmeService) {
        File fichierExistant = new File(Constantes.FICHIER_SAUVEGARDE);
        if (fichierExistant.exists()) {
            if (!ConsoleUtil.confirmer("Le fichier '" + Constantes.FICHIER_SAUVEGARDE + "' existe deja. Ecraser ?")) {
                System.out.println("Sauvegarde annulee.");
                return;
            }
        }

        try {
            FileWriter w = new FileWriter(Constantes.FICHIER_SAUVEGARDE);
            Groupe promoGT = etudiantService.getPromoGT();
            Programme prog = programmeService.getProgramme();

            // --- Timestamp ---
            w.write("# Sauvegarde ENET'Com - " + new java.util.Date().toString() + "\n");

            // --- Section Programme ---
            w.write("PROGRAMME:" + prog.getNbMatieres() + "\n");
            for (int i = 0; i < prog.getNbMatieres(); i++) {
                MatiereDefinition md = prog.getMatiere(i);
                int idProf = (md.getEnseignant() != null) ? md.getEnseignant().getId() : -1;
                w.write(md.getNom() + ";" + md.getNomUE() + ";" + md.getCoefficient() + ";" + idProf + "\n");
            }

            // --- Section Professeurs ---
            w.write("PROFS:" + profService.getNbProfesseurs() + "\n");
            for (int i = 0; i < profService.getNbProfesseurs(); i++) {
                Professeur p = profService.getCorpsEnseignant()[i];
                w.write(p.getId() + ";" + p.getNom() + ";" + p.getPrenom() + ";"
                        + p.getDepartement() + ";" + p.getSpecialite() + "\n");
            }

            // --- Section Personnel Administratif ---
            w.write("ADMINS:" + adminService.getNbAdmins() + "\n");
            for (int i = 0; i < adminService.getNbAdmins(); i++) {
                PersonnelAdministratif a = adminService.getAdministration()[i];
                w.write(a.getId() + ";" + a.getNom() + ";" + a.getPrenom() + ";"
                        + a.getPoste() + ";" + a.getBureau() + "\n");
            }

            // --- Section Etudiants ---
            w.write("ETUDIANTS:" + promoGT.getNbEtudiants() + "\n");
            for (int i = 0; i < promoGT.getNbEtudiants(); i++) {
                Etudiant e = promoGT.getEtudiant(i);
                w.write(e.getId() + ";" + e.getNom() + ";" + e.getPrenom() + ";"
                        + e.getMaxMatieres() + ";" + e.getNbMatieres() + "\n");
                for (int j = 0; j < e.getNbMatieres(); j++) {
                    Matiere m = e.getMatieres()[j];
                    int idProf = (m.getEnseignant() != null) ? m.getEnseignant().getId() : -1;
                    w.write(m.getNom() + ";" + m.getNomUE() + ";" + m.getCoefficient() + ";"
                            + m.getNoteDS() + ";" + m.getNoteExamen() + ";"
                            + m.getNbAbsences() + ";" + idProf + "\n");
                }
            }
            w.close();
            System.out.println("-> Sauvegarde reussie dans '" + Constantes.FICHIER_SAUVEGARDE + "'");
        } catch (IOException ex) {
            System.out.println("Erreur sauvegarde : " + ex.getMessage());
        }
    }

    /**
     * Charge toutes les donnees depuis le fichier texte.
     */
    public static void chargerDonnees(ProfesseurService profService,
                                       AdminService adminService,
                                       EtudiantService etudiantService,
                                       AnnuaireService annuaireService,
                                       ProgrammeService programmeService) {
        File f = new File(Constantes.FICHIER_SAUVEGARDE);
        if (!f.exists()) {
            System.out.println("Fichier '" + Constantes.FICHIER_SAUVEGARDE + "' introuvable.");
            return;
        }

        Scanner s = null;
        try {
            s = new Scanner(f);
            annuaireService.reinitialiser();

            // --- Ignorer le timestamp ---
            String ligne = s.nextLine().trim();
            if (ligne.startsWith("#")) {
                System.out.println("Fichier sauvegarde le : " + ligne.substring(ligne.indexOf("-") + 2));
                ligne = s.nextLine().trim();
            }

            // --- Charger Professeurs (doivent etre charges AVANT le programme) ---
            // On doit d'abord trouver la section PROFS
            // Le format peut commencer par PROGRAMME ou PROFS selon la version

            if (ligne.startsWith("PROGRAMME:")) {
                // Nouveau format : lire le programme, mais les profs doivent etre charges d'abord
                // Sauvegarder les lignes du programme pour les traiter apres les profs
                int nbProg = Integer.parseInt(ligne.split(":")[1]);
                String[] lignesProgramme = new String[nbProg];
                for (int i = 0; i < nbProg; i++) {
                    lignesProgramme[i] = s.nextLine();
                }

                // Charger les Profs
                ligne = s.nextLine().trim();
                int nbP = Integer.parseInt(ligne.split(":")[1]);
                profService.reinitialiser(nbP);
                for (int i = 0; i < nbP; i++) {
                    String[] t = s.nextLine().split(";");
                    Professeur p = new Professeur(Integer.parseInt(t[0].trim()), t[1].trim(), t[2].trim(),
                            t[3].trim(), t[4].trim());
                    profService.ajouterProfesseur(p);
                }

                // Maintenant reconstruire le programme (les profs sont disponibles)
                Programme prog = new Programme(Constantes.NOM_PROMOTION, Math.max(nbProg, 2));
                for (int i = 0; i < nbProg; i++) {
                    String[] t = lignesProgramme[i].split(";");
                    Professeur prof = profService.trouverProfesseur(Integer.parseInt(t[3].trim()));
                    prog.ajouterMatiere(new MatiereDefinition(t[0].trim(), t[1].trim(),
                            Double.parseDouble(t[2].trim()), prof));
                }
                programmeService.setProgramme(prog);

            } else if (ligne.startsWith("PROFS:")) {
                // Ancien format (retrocompatibilite) : pas de programme
                int nbP = Integer.parseInt(ligne.split(":")[1]);
                profService.reinitialiser(nbP);
                for (int i = 0; i < nbP; i++) {
                    String[] t = s.nextLine().split(";");
                    Professeur p = new Professeur(Integer.parseInt(t[0].trim()), t[1].trim(), t[2].trim(),
                            t[3].trim(), t[4].trim());
                    profService.ajouterProfesseur(p);
                }
            } else {
                // Tres ancien format (nombre brut, pas de prefixe)
                int nbP = Integer.parseInt(ligne);
                profService.reinitialiser(nbP);
                for (int i = 0; i < nbP; i++) {
                    String[] t = s.nextLine().split(";");
                    Professeur p = new Professeur(Integer.parseInt(t[0].trim()), t[1].trim(), t[2].trim(),
                            t[3].trim(), t[4].trim());
                    profService.ajouterProfesseur(p);
                }
            }

            // --- Charger Admins ---
            ligne = s.nextLine().trim();
            int nbA = ligne.contains(":") ? Integer.parseInt(ligne.split(":")[1]) : Integer.parseInt(ligne);
            adminService.reinitialiser(nbA);
            for (int i = 0; i < nbA; i++) {
                String[] t = s.nextLine().split(";");
                PersonnelAdministratif a = new PersonnelAdministratif(Integer.parseInt(t[0].trim()),
                        t[1].trim(), t[2].trim(), t[3].trim(), t[4].trim());
                adminService.ajouterAdmin(a);
            }

            // --- Charger Etudiants ---
            ligne = s.nextLine().trim();
            int nbE = ligne.contains(":") ? Integer.parseInt(ligne.split(":")[1]) : Integer.parseInt(ligne);
            Groupe nouveauGroupe = new Groupe(Constantes.NOM_PROMOTION, Math.max(nbE, Constantes.CAPACITE_INITIALE));
            for (int i = 0; i < nbE; i++) {
                String[] t = s.nextLine().split(";");
                Etudiant e = new Etudiant(Integer.parseInt(t[0].trim()), t[1].trim(), t[2].trim(),
                        Integer.parseInt(t[3].trim()));
                int nbM = Integer.parseInt(t[4].trim());
                for (int j = 0; j < nbM; j++) {
                    String[] tm = s.nextLine().split(";");
                    Professeur prof = profService.trouverProfesseur(Integer.parseInt(tm[6].trim()));
                    e.ajouterMatiere(new Matiere(tm[0].trim(), tm[1].trim(),
                            Double.parseDouble(tm[2].trim()), Double.parseDouble(tm[3].trim()),
                            Double.parseDouble(tm[4].trim()), Integer.parseInt(tm[5].trim()), prof));
                }
                nouveauGroupe.ajouterEtudiant(e);
                annuaireService.ajouter(e);
            }

            etudiantService.setPromoGT(nouveauGroupe);
            System.out.println("-> Chargement reussi ! (" + profService.getNbProfesseurs() + " profs, "
                    + adminService.getNbAdmins() + " admins, " + nbE + " etudiants, "
                    + programmeService.getProgramme().getNbMatieres() + " matieres au programme)");
        } catch (NumberFormatException ex) {
            System.out.println("Erreur chargement : Format de nombre invalide - " + ex.getMessage());
        } catch (Exception ex) {
            System.out.println("Erreur chargement : " + ex.getMessage());
        } finally {
            if (s != null) s.close();
        }
    }
}
