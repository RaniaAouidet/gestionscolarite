package gestionscolarite.model;

/**
 * Classe abstraite representant une personne dans le systeme ENET'Com.
 * Implemente Affichable et definit le contrat decrireRole().
 * Encapsulation : tous les champs sont prives avec getters/setters.
 */
public abstract class Personne implements Affichable {
    private int id;
    private String nom;
    private String prenom;

    public Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    // --- Getters ---
    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }

    // --- Setters ---
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    // --- Methode abstraite (Polymorphisme) ---
    public abstract String decrireRole();

    // --- Implementation de l'interface Affichable ---
    @Override
    public void afficherDetails() {
        System.out.printf("[%d] %s %s - %s\n", id, nom.toUpperCase(), prenom, decrireRole());
    }
}
