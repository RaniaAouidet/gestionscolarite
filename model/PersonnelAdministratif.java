package gestionscolarite.model;

/**
 * Represente un membre du personnel administratif a ENET'Com.
 * Herite de Personne (Polymorphisme).
 */
public class PersonnelAdministratif extends Personne {
    private String poste;
    private String bureau;

    public PersonnelAdministratif(int id, String nom, String prenom, String poste, String bureau) {
        super(id, nom, prenom);
        this.poste = poste;
        this.bureau = bureau;
    }

    // --- Getters ---
    public String getPoste() { return poste; }
    public String getBureau() { return bureau; }

    // --- Setters ---
    public void setPoste(String poste) { this.poste = poste; }
    public void setBureau(String bureau) { this.bureau = bureau; }

    @Override
    public String decrireRole() {
        return "Administration : " + poste + " (Bureau: " + bureau + ")";
    }
}
