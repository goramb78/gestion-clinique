package com.bibliotheque.gestion_clinique.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Empêcher l'instanciation
    private PasswordUtil() {}

    // Hasher un mot de passe
    public static String hasher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt());
    }

    // Vérifier un mot de passe
    public static boolean verifier(String motDePasse, String hash) {
        return BCrypt.checkpw(motDePasse, hash);
    }
}