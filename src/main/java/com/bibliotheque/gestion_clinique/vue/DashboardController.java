package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.service.UtilisateurService;
import com.bibliotheque.gestion_clinique.util.SessionUtilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label     userLabel;
    @FXML private StackPane mainContent;

    private final UtilisateurService service = new UtilisateurService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        userLabel.setText(
                SessionUtilisateur.getPrenom() + " " +
                        SessionUtilisateur.getNom()    + " | " +
                        SessionUtilisateur.getRole()
        );
    }

    @FXML
    private void handleAccueil() {
        mainContent.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/accueil.fxml")
            );
            mainContent.getChildren().add(loader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePatients() {
        mainContent.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/patients.fxml")
            );
            mainContent.getChildren().add(loader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRendezVous() {
        mainContent.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/rendezVous.fxml")
            );
            mainContent.getChildren().add(loader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleConsultations() {
        mainContent.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/consultations.fxml")
            );
            mainContent.getChildren().add(loader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleFactures() {
        mainContent.getChildren().clear();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/factures.fxml")
            );
            mainContent.getChildren().add(loader.load());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeconnexion() {
        service.deconnecter();
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/bibliotheque/gestion_clinique/fxml/login.fxml")
            );
            Scene scene = new Scene(loader.load(), 600, 400);
            Stage stage = (Stage) userLabel.getScene().getWindow();
            stage.setTitle("Gestion Clinique Médicale");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}