package com.bibliotheque.gestion_clinique.util;

import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.Role;
import com.bibliotheque.gestion_clinique.repository.UtilisateurRepository;

public class DataInitializer {

    private static final UtilisateurRepository repository =
            new UtilisateurRepository();

    // Empêcher l'instanciation
    private DataInitializer() {}

    public static void initialiser() {
        // Créer l'admin par défaut s'il n'existe pas
        if (repository.findByEmail("admin@clinique.com").isEmpty()) {
            Utilisateur admin = new Utilisateur(
                    "Admin",
                    "Super",
                    "admin@clinique.com",
                    PasswordUtil.hasher("admin123"),
                    Role.ADMIN
            );
            repository.save(admin);
            System.out.println(" Admin créé : admin@clinique.com / admin123");
        }

        // Créer un médecin par défaut
        if (repository.findByEmail("medecin@clinique.com").isEmpty()) {
            Utilisateur medecin = new Utilisateur(
                    "Dupont",
                    "Jean",
                    "medecin@clinique.com",
                    PasswordUtil.hasher("medecin123"),
                    Role.MEDECIN
            );
            repository.save(medecin);
            System.out.println(" Médecin créé : medecin@clinique.com / medecin123");
        }

        // Créer une réceptionniste par défaut
        if (repository.findByEmail("reception@clinique.com").isEmpty()) {
            Utilisateur reception = new Utilisateur(
                    "Martin",
                    "Sophie",
                    "reception@clinique.com",
                    PasswordUtil.hasher("reception123"),
                    Role.RECEPTIONNISTE
            );
            repository.save(reception);
            System.out.println(" Réceptionniste créée : reception@clinique.com / reception123");
        }
    }
}