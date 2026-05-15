package dao;

import model.Medicament;
import java.util.List;

public interface MedicamentDAO {
    List<Medicament> findAll();
    List<Medicament> findByKeyword(String keyword, int limit, int offset);
    int countByKeyword(String keyword);
    Medicament findById(long id);
    void insert(Medicament m);
    void update(Medicament m);
    void delete(long id);
    List<Medicament> findStockCritique();
    List<Medicament> findProchesPeremption();
    List<Object[]> findTop10PlusVendus();
    double getValeurTotaleStock();
}