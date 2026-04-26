package gestionscolarite.util;

/**
 * Classe contenant toutes les constantes du systeme de gestion scolaire.
 * Elimine les "nombres magiques" du code.
 */
public class Constantes {
    // Coefficients de calcul des moyennes
    public static final double COEFF_DS = 0.3;
    public static final double COEFF_EXAMEN = 0.7;

    // Seuil d'absences pour elimination
    public static final int SEUIL_ABSENCES = 3;

    // Seuil d'admission (moyenne >= 10)
    public static final double SEUIL_ADMISSION = 10.0;

    // Seuils de mentions
    public static final double SEUIL_TRES_BIEN = 16.0;
    public static final double SEUIL_BIEN = 14.0;
    public static final double SEUIL_ASSEZ_BIEN = 12.0;

    // Capacite initiale par defaut pour les tableaux dynamiques
    public static final int CAPACITE_INITIALE = 2;

    // Nom du fichier de sauvegarde
    public static final String FICHIER_SAUVEGARDE = "enetcom_complet.txt";

    // Nom de la promotion
    public static final String NOM_PROMOTION = "1ere Annee Genie des Telecommunications";

    /**
     * Retourne la mention textuelle selon la moyenne.
     */
    public static String getMention(double moyenne) {
        if (moyenne >= SEUIL_TRES_BIEN) return "Tres Bien";
        if (moyenne >= SEUIL_BIEN) return "Bien";
        if (moyenne >= SEUIL_ASSEZ_BIEN) return "Assez Bien";
        if (moyenne >= SEUIL_ADMISSION) return "Passable";
        return "Ajourne(e)";
    }
}
