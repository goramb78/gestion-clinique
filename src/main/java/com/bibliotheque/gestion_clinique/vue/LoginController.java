package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.service.UtilisateurService;
import com.bibliotheque.gestion_clinique.util.SessionUtilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final UtilisateurService service = new UtilisateurService();

    @FXML
    private void handleLogin() {
        String email    = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs !");
            return;
        }

        boolean succes = service.connecter(email, password);

        if (succes) {
            ouvrirDashboard();
        } else {
            errorLabel.setText("Email ou mot de passe incorrect !");
            passwordField.clear();
        }
    }

    private void ouvrirDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/dashboard.fxml")
            );
            Scene scene = new Scene(loader.load(), 900, 600);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("Gestion Clinique — " +
                    SessionUtilisateur.getPrenom() + " " +
                    SessionUtilisateur.getNom());
            stage.setScene(scene);
            stage.setResizable(true);
            stage.show();
        } catch (Exception e) {
            errorLabel.setText("Erreur lors du chargement !");
            e.printStackTrace();
        }
    }
}