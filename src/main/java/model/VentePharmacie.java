package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class VentePharmacie {

    private Long id;
    private Long pharmacienId;
    private String pharmacienNom;  // pour affichage JSP (JOIN)
    private LocalDateTime dateHeure;
    private String patientNom;
    private String medecinNom;
    private BigDecimal totalFcfa;
    private String numeroFacture;

    // Liste des lignes de vente (chargée séparément)
    private List<LigneVentePharma> lignes;

    // ==================== Constructeurs ====================

    public VentePharmacie() {}

    public VentePharmacie(Long id, Long pharmacienId, LocalDateTime dateHeure,
                          String patientNom, String medecinNom,
                          BigDecimal totalFcfa, String numeroFacture) {
        this.id = id;
        this.pharmacienId = pharmacienId;
        this.dateHeure = dateHeure;
        this.patientNom = patientNom;
        this.medecinNom = medecinNom;
        this.totalFcfa = totalFcfa;
        this.numeroFacture = numeroFacture;
    }

    // ==================== Getters / Setters ====================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getPharmacienId() { return pharmacienId; }
    public void setPharmacienId(Long pharmacienId) { this.pharmacienId = pharmacienId; }

    public String getPharmacienNom() { return pharmacienNom; }
    public void setPharmacienNom(String pharmacienNom) { this.pharmacienNom = pharmacienNom; }

    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }

    public String getPatientNom() { return patientNom; }
    public void setPatientNom(String patientNom) { this.patientNom = patientNom; }

    public String getMedecinNom() { return medecinNom; }
    public void setMedecinNom(String medecinNom) { this.medecinNom = medecinNom; }

    public BigDecimal getTotalFcfa() { return totalFcfa; }
    public void setTotalFcfa(BigDecimal totalFcfa) { this.totalFcfa = totalFcfa; }

    public String getNumeroFacture() { return numeroFacture; }
    public void setNumeroFacture(String numeroFacture) { this.numeroFacture = numeroFacture; }

    public List<LigneVentePharma> getLignes() { return lignes; }
    public void setLignes(List<LigneVentePharma> lignes) { this.lignes = lignes; }

    // ==================== toString ====================

    @Override
    public String toString() {
        return "VentePharmacie{id=" + id + ", numeroFacture=" + numeroFacture +
               ", total=" + totalFcfa + ", date=" + dateHeure + "}";
    }
}