package gestionscolarite.util;

import java.util.Scanner;

/**
 * Utilitaires de saisie console avec validation.
 * Centralise toutes les methodes de lecture d'entree utilisateur.
 */
public class ConsoleUtil {
    private static Scanner scanner = new Scanner(System.in);

    public static int lireInt(String msg) {
        System.out.print(msg);
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            System.out.println("Entree invalide. Veuillez entrer un nombre entier.");
            return lireInt(msg);
        }
    }

    public static int lireInt(String msg, int min, int max) {
        int val = lireInt(msg);
        if (val >= min && val <= max) return val;
        System.out.println("Doit etre entre " + min + " et " + max);
        return lireInt(msg, min, max);
    }

    public static double lireDouble(String msg, double min, double max) {
        System.out.print(msg);
        try {
            double v = Double.parseDouble(scanner.nextLine());
            if (v >= min && v <= max) return v;
            System.out.println("Doit etre entre " + min + " et " + max);
            return lireDouble(msg, min, max);
        } catch (Exception e) {
            System.out.println("Entree invalide. Veuillez entrer un nombre.");
            return lireDouble(msg, min, max);
        }
    }

    public static String lireTexte(String msg) {
        System.out.print(msg);
        return scanner.nextLine();
    }

    /**
     * Lit un texte non vide. Redemande si l'utilisateur entre une chaine vide.
     */
    public static String lireTexteNonVide(String msg) {
        String texte = lireTexte(msg).trim();
        if (texte.isEmpty()) {
            System.out.println("Ce champ ne peut pas etre vide.");
            return lireTexteNonVide(msg);
        }
        return texte;
    }

    public static boolean confirmer(String msg) {
        String reponse = lireTexte(msg + " (oui/non) : ");
        return reponse.equalsIgnoreCase("oui") || reponse.equalsIgnoreCase("o");
    }
}
