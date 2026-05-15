package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Medicament {

    private Long id;
    private String code;
    private String denomination;
    private String forme;        // COMPRIME, SIROP, INJECTION, POMMADE, GOUTTES
    private String dosage;
    private int stockActuel;
    private int stockMinimum;
    private BigDecimal prixAchat;
    private BigDecimal prixVente;
    private LocalDate datePeremption;
    private Long fournisseurId;
    private String fournisseurNom; // pour affichage JSP (JOIN)
    private boolean surOrdonnance;

    // ==================== Constructeurs ====================

    public Medicament() {}

    public Medicament(Long id, String code, String denomination, String forme,
                      String dosage, int stockActuel, int stockMinimum,
                      BigDecimal prixAchat, BigDecimal prixVente,
                      LocalDate datePeremption, Long fournisseurId,
                      boolean surOrdonnance) {
        this.id = id;
        this.code = code;
        this.denomination = denomination;
        this.forme = forme;
        this.dosage = dosage;
        this.stockActuel = stockActuel;
        this.stockMinimum = stockMinimum;
        this.prixAchat = prixAchat;
        this.prixVente = prixVente;
        this.datePeremption = datePeremption;
        this.fournisseurId = fournisseurId;
        this.surOrdonnance = surOrdonnance;
    }

    // ==================== Méthode utile ====================

    // Retourne true si le stock est en dessous du minimum
    public boolean isStockCritique() {
        return this.stockActuel < this.stockMinimum;
    }

    // Retourne true si le médicament expire dans moins de 30 jours
    public boolean isProchePremption() {
        if (this.datePeremption == null) return false;
        return this.datePeremption.isBefore(LocalDate.now().plusDays(30));
    }

    // ==================== Getters / Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDenomination() { return denomination; }
    public void setDenomination(String denomination) { this.denomination = denomination; }

    public String getForme() { return forme; }
    public void setForme(String forme) { this.forme = forme; }

    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }

    public int getStockActuel() { return stockActuel; }
    public void setStockActuel(int stockActuel) { this.stockActuel = stockActuel; }

    public int getStockMinimum() { return stockMinimum; }
    public void setStockMinimum(int stockMinimum) { this.stockMinimum = stockMinimum; }

    public BigDecimal getPrixAchat() { return prixAchat; }
    public void setPrixAchat(BigDecimal prixAchat) { this.prixAchat = prixAchat; }

    public BigDecimal getPrixVente() { return prixVente; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }

    public LocalDate getDatePeremption() { return datePeremption; }
    public void setDatePeremption(LocalDate datePeremption) { this.datePeremption = datePeremption; }

    public Long getFournisseurId() { return fournisseurId; }
    public void setFournisseurId(Long fournisseurId) { this.fournisseurId = fournisseurId; }

    public String getFournisseurNom() { return fournisseurNom; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }

    public boolean isSurOrdonnance() { return surOrdonnance; }
    public void setSurOrdonnance(boolean surOrdonnance) { this.surOrdonnance = surOrdonnance; }

    // ==================== toString ====================

    @Override
    public String toString() {
        return "Medicament{id=" + id + ", code=" + code +
               ", denomination=" + denomination + ", stock=" + stockActuel + "}";
    }
}