package model;

public class Fournisseur {

    private Long id;
    private String nom;
    private String telephone;
    private String email;
    private int delaiLivraisonJours;

    // ==================== Constructeurs ====================

    public Fournisseur() {}

    public Fournisseur(Long id, String nom, String telephone,
                       String email, int delaiLivraisonJours) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.email = email;
        this.delaiLivraisonJours = delaiLivraisonJours;
    }

    // ==================== Getters / Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(int delaiLivraisonJours) {
        this.delaiLivraisonJours = delaiLivraisonJours;
    }

    // ==================== toString ====================

    @Override
    public String toString() {
        return "Fournisseur{id=" + id + ", nom=" + nom +
               ", telephone=" + telephone + "}";
    }
}