package dao;

import model.Utilisateur;

public interface UtilisateurDAO {
    Utilisateur findByLogin(String login);
    void insert(Utilisateur u);
    void updateMotDePasse(long id, String nouveauHash);
}