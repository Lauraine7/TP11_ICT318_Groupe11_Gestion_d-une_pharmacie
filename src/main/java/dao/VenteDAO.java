package dao;

import model.VentePharmacie;
import model.LigneVentePharma;
import java.util.List;

public interface VenteDAO {
    void creerVente(VentePharmacie vente, List<LigneVentePharma> lignes);
    List<VentePharmacie> findAll(int limit, int offset);
    int countAll();
    VentePharmacie findById(long id);
    List<LigneVentePharma> findLignesByVenteId(long venteId);
    List<Object[]> getCAHebdomadaire();
    String genererNumeroFacture();
}