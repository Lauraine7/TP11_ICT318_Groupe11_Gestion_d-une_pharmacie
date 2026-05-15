package model;

import java.math.BigDecimal;

public class LigneVentePharma {

    private Long id;
    private Long venteId;
    private Long medicamentId;
    private String medicamentNom;  // pour affichage JSP (JOIN)
    private int quantite;
    private BigDecimal prixUnitaire;

    // ==================== Constructeurs ====================

    public LigneVentePharma() {}

    public LigneVentePharma(Long id, Long venteId, Long medicamentId,
                             int quantite, BigDecimal prixUnitaire) {
        this.id = id;
        this.venteId = venteId;
        this.medicamentId = medicamentId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    // ==================== Méthode utile ====================

    // Calcule le sous-total de la ligne
    public BigDecimal getSousTotal() {
        if (prixUnitaire == null) return BigDecimal.ZERO;
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    // ==================== Getters / Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVenteId() { return venteId; }
    public void setVenteId(Long venteId) { this.venteId = venteId; }

    public Long getMedicamentId() { return medicamentId; }
    public void setMedicamentId(Long medicamentId) { this.medicamentId = medicamentId; }

    public String getMedicamentNom() { return medicamentNom; }
    public void setMedicamentNom(String medicamentNom) { this.medicamentNom = medicamentNom; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }

    // ==================== toString ====================

    @Override
    public String toString() {
        return "LigneVentePharma{id=" + id + ", medicamentId=" + medicamentId +
               ", quantite=" + quantite + ", prixUnitaire=" + prixUnitaire +
               ", sousTotal=" + getSousTotal() + "}";
    }
}