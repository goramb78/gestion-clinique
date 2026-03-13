package com.bibliotheque.gestion_clinique.service;

import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.Role;
import com.bibliotheque.gestion_clinique.repository.UtilisateurRepository;
import com.bibliotheque.gestion_clinique.util.PasswordUtil;
import com.bibliotheque.gestion_clinique.util.SessionUtilisateur;
import java.util.List;
import java.util.Optional;

public class UtilisateurService {

    private final UtilisateurRepository repository = new UtilisateurRepository();

    // Connexion
    public boolean connecter(String email, String motDePasse) {
        Optional<Utilisateur> opt = repository.findByEmail(email);
        if (opt.isEmpty()) return false;

        Utilisateur u = opt.get();
        if (!PasswordUtil.verifier(motDePasse, u.getMotDePasse())) return false;

        SessionUtilisateur.ouvrirSession(u);
        return true;
    }

    // Déconnexion
    public void deconnecter() {
        SessionUtilisateur.fermerSession();
    }

    // Créer un utilisateur
    public void creer(String nom, String prenom, String email,
                      String motDePasse, Role role) {
        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Email déjà utilisé !");
        }

        String hash = PasswordUtil.hasher(motDePasse);
        Utilisateur u = new Utilisateur(nom, prenom, email, hash, role);
        repository.save(u);
    }

    // Modifier un utilisateur
    public void modifier(Utilisateur u) {
        repository.update(u);
    }

    // Supprimer un utilisateur
    public void supprimer(Long id) {
        repository.delete(id);
    }

    // Lister tous les utilisateurs
    public List<Utilisateur> listerTous() {
        return repository.findAll();
    }

    // Lister par rôle
    public List<Utilisateur> listerParRole(Role role) {
        return repository.findByRole(role);
    }

    // Lister les médecins uniquement
    public List<Utilisateur> listerMedecins() {
        return repository.findByRole(Role.MEDECIN);
    }
}