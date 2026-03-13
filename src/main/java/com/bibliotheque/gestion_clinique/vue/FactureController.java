package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.modele.Consultation;
import com.bibliotheque.gestion_clinique.modele.Facture;
import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.enums.StatutPaiement;
import com.bibliotheque.gestion_clinique.service.ConsultationService;
import com.bibliotheque.gestion_clinique.service.FactureService;
import com.bibliotheque.gestion_clinique.service.PatientService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class FactureController implements Initializable {

    @FXML private TableView<Facture>                facturesTable;
    @FXML private TableColumn<Facture, Long>        colId;
    @FXML private TableColumn<Facture, LocalDate>   colDate;
    @FXML private TableColumn<Facture, String>      colPatient;
    @FXML private TableColumn<Facture, Double>      colMontant;
    @FXML private TableColumn<Facture, String>      colModePaiement;
    @FXML private TableColumn<Facture, StatutPaiement> colStatut;
    @FXML private TableColumn<Facture, Void>        colActions;
    @FXML private Label                             messageLabel;

    private final FactureService      service        = new FactureService();
    private final PatientService      patientService = new PatientService();
    private final ConsultationService consultService = new ConsultationService();

    private ObservableList<Facture> facturesList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerFactures();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
        colModePaiement.setCellValueFactory(new PropertyValueFactory<>("modePaiement"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        colPatient.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPatient().toString()
                )
        );

        // Colonne Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnPayer     = new Button("💳 Payer");
            private final Button btnPDF       = new Button("📄 PDF");
            private final Button btnSupprimer = new Button("🗑️");
            private final HBox   hbox = new HBox(5,
                    btnPayer, btnPDF, btnSupprimer);

            {
                btnPayer.setStyle(
                        "-fx-background-color: #27ae60; " +
                                "-fx-text-fill: white; -fx-cursor: hand;");
                btnPDF.setStyle(
                        "-fx-background-color: #3498db; " +
                                "-fx-text-fill: white; -fx-cursor: hand;");
                btnSupprimer.setStyle(
                        "-fx-background-color: #e74c3c; -fx-cursor: hand;");

                btnPayer.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    service.marquerPaye(f.getId());
                    afficherSucces("Facture marquée comme payée !");
                    chargerFactures();
                });

                btnPDF.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    genererPDF(f);
                });

                btnSupprimer.setOnAction(e -> {
                    Facture f = getTableView().getItems().get(getIndex());
                    confirmerSuppression(f);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }

    private void chargerFactures() {
        List<Facture> liste = service.listerTous();
        facturesList = FXCollections.observableArrayList(liste);
        facturesTable.setItems(facturesList);
    }

    @FXML
    private void handleTous() {
        chargerFactures();
    }

    @FXML
    private void handlePayees() {
        List<Facture> liste = service.listerParStatut(StatutPaiement.PAYE);
        facturesList = FXCollections.observableArrayList(liste);
        facturesTable.setItems(facturesList);
    }

    @FXML
    private void handleNonPayees() {
        List<Facture> liste = service.listerParStatut(StatutPaiement.NON_PAYE);
        facturesList = FXCollections.observableArrayList(liste);
        facturesTable.setItems(facturesList);
    }

    @FXML
    private void handleAjouter() {
        Dialog<Facture> dialog = creerDialog();
        dialog.showAndWait().ifPresent(f -> {
            try {
                service.generer(
                        f.getMontant(), f.getModePaiement(),
                        f.getPatient(), f.getConsultation()
                );
                afficherSucces("Facture générée !");
                chargerFactures();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void confirmerSuppression(Facture f) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la facture ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                service.supprimer(f.getId());
                afficherSucces("Facture supprimée !");
                chargerFactures();
            }
        });
    }

    private void genererPDF(Facture f) {
        try {
            com.bibliotheque.gestion_clinique.util.PDFUtil.genererFacture(f);
            afficherSucces("PDF généré avec succès !");
        } catch (Exception e) {
            afficherErreur("Erreur PDF : " + e.getMessage());
        }
    }

    private Dialog<Facture> creerDialog() {
        Dialog<Facture> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Facture");

        // Champs
        ComboBox<Patient>      patientCombo   = new ComboBox<>(
                FXCollections.observableArrayList(patientService.listerTous()));
        ComboBox<Consultation> consultCombo   = new ComboBox<>(
                FXCollections.observableArrayList(consultService.listerTous()));
        TextField              montantField   = new TextField();
        ComboBox<String>       modeCombo      = new ComboBox<>(
                FXCollections.observableArrayList(
                        "Espèces", "Carte bancaire", "Virement", "Chèque"
                ));

        montantField.setPromptText("Montant en DH");

        // Mise en page
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Patient *"),      0, 0); grid.add(patientCombo,  1, 0);
        grid.add(new Label("Consultation *"), 0, 1); grid.add(consultCombo,  1, 1);
        grid.add(new Label("Montant (DH) *"), 0, 2); grid.add(montantField,  1, 2);
        grid.add(new Label("Mode paiement"),  0, 3); grid.add(modeCombo,     1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Facture f = new Facture();
                f.setPatient(patientCombo.getValue());
                f.setConsultation(consultCombo.getValue());
                f.setMontant(Double.parseDouble(montantField.getText().trim()));
                f.setModePaiement(modeCombo.getValue());
                return f;
            }
            return null;
        });

        return dialog;
    }

    private void afficherSucces(String msg) {
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText("✅ " + msg);
    }

    private void afficherErreur(String msg) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText("❌ " + msg);
    }
}