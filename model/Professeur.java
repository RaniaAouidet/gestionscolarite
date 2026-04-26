package gestionscolarite.model;

/**
 * Represente un professeur a ENET'Com.
 * Herite de Personne (Polymorphisme).
 */
public class Professeur extends Personne {
    private String departement;
    private String specialite;

    public Professeur(int id, String nom, String prenom, String departement, String specialite) {
        super(id, nom, prenom);
        this.departement = departement;
        this.specialite = specialite;
    }

    // --- Getters ---
    public String getDepartement() { return departement; }
    public String getSpecialite() { return specialite; }

    // --- Setters ---
    public void setDepartement(String departement) { this.departement = departement; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    @Override
    public String decrireRole() {
        return "Professeur(e) en " + specialite + " (Dep. " + departement + ")";
    }
}
