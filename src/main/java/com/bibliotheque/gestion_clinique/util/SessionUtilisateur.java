package com.bibliotheque.gestion_clinique.util;

import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.Role;

public class SessionUtilisateur {

    private static Long idUtilisateur;
    private static String nom;
    private static String prenom;
    private static String email;
    private static Role role;

    // Empêcher l'instanciation
    private SessionUtilisateur() {}

    // Ouvrir la session
    public static void ouvrirSession(Utilisateur utilisateur) {
        idUtilisateur = utilisateur.getId();
        nom           = utilisateur.getNom();
        prenom        = utilisateur.getPrenom();
        email         = utilisateur.getEmail();
        role          = utilisateur.getRole();
    }

    // Fermer la session
    public static void fermerSession() {
        idUtilisateur = null;
        nom           = null;
        prenom        = null;
        email         = null;
        role          = null;
    }

    // Vérifications
    public static boolean estConnecte()       { return idUtilisateur != null; }
    public static boolean estAdmin()          { return role == Role.ADMIN; }
    public static boolean estMedecin()        { return role == Role.MEDECIN; }
    public static boolean estReceptionniste() { return role == Role.RECEPTIONNISTE; }

    // Getters
    public static Long   getIdUtilisateur() { return idUtilisateur; }
    public static String getNom()           { return nom; }
    public static String getPrenom()        { return prenom; }
    public static String getEmail()         { return email; }
    public static Role   getRole()          { return role; }
}