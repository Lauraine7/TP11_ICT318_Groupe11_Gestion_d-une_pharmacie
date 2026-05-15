package model;

public class Utilisateur {

    private Long id;
    private String login;
    private String motDePasse;
    private String role;  // ADMIN, PHARMACIEN, CAISSIER
    private String nom;

    // ==================== Constructeurs ====================

    public Utilisateur() {}

    public Utilisateur(Long id, String login, String motDePasse, String role, String nom) {
        this.id = id;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
        this.nom = nom;
    }

    // ==================== Getters / Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    // ==================== toString ====================

    @Override
    public String toString() {
        return "Utilisateur{id=" + id + ", login=" + login + ", role=" + role + ", nom=" + nom + "}";
    }
}