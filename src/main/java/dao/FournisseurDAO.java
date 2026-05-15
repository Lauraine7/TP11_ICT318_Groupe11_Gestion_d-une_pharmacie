package dao;

import model.Fournisseur;
import java.util.List;

public interface FournisseurDAO {
    List<Fournisseur> findAll();
    List<Fournisseur> findByKeyword(String keyword, int limit, int offset);
    int countByKeyword(String keyword);
    Fournisseur findById(long id);
    void insert(Fournisseur f);
    void update(Fournisseur f);
    void delete(long id);
}