package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.modele.Consultation;
import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.RendezVous;
import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.service.ConsultationService;
import com.bibliotheque.gestion_clinique.service.PatientService;
import com.bibliotheque.gestion_clinique.service.RendezVousService;
import com.bibliotheque.gestion_clinique.service.UtilisateurService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class ConsultationController implements Initializable {

    @FXML private TableView<Consultation>              consultationsTable;
    @FXML private TableColumn<Consultation, Long>      colId;
    @FXML private TableColumn<Consultation, LocalDate> colDate;
    @FXML private TableColumn<Consultation, String>    colPatient;
    @FXML private TableColumn<Consultation, String>    colMedecin;
    @FXML private TableColumn<Consultation, String>    colDiagnostic;
    @FXML private TableColumn<Consultation, Void>      colActions;
    @FXML private Label                                messageLabel;

    private final ConsultationService service        = new ConsultationService();
    private final PatientService      patientService = new PatientService();
    private final RendezVousService   rvService      = new RendezVousService();
    private final UtilisateurService  medecinService = new UtilisateurService();

    private ObservableList<Consultation> consultationsList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerConsultations();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDiagnostic.setCellValueFactory(new PropertyValueFactory<>("diagnostic"));

        colPatient.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPatient().toString()
                )
        );

        colMedecin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMedecin().toString()
                )
        );

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir      = new Button("Voir");
            private final Button btnModifier  = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox   hbox = new HBox(5,
                    btnVoir, btnModifier, btnSupprimer);

            {
                btnVoir.setStyle(
                        "-fx-background-color: #3498db; " +
                                "-fx-text-fill: white; -fx-cursor: hand;");
                btnModifier.setStyle(
                        "-fx-background-color: #f39c12; " +
                                "-fx-text-fill: white; -fx-cursor: hand;");
                btnSupprimer.setStyle(
                        "-fx-background-color: #e74c3c; " +
                                "-fx-text-fill: white; -fx-cursor: hand;");

                btnVoir.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    afficherDetails(c);
                });

                btnModifier.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    ouvrirFormulaireModification(c);
                });

                btnSupprimer.setOnAction(e -> {
                    Consultation c = getTableView().getItems().get(getIndex());
                    confirmerSuppression(c);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }

    private void chargerConsultations() {
        List<Consultation> liste = service.listerTous();
        consultationsList = FXCollections.observableArrayList(liste);
        consultationsTable.setItems(consultationsList);
    }

    @FXML
    private void handleTous() {
        chargerConsultations();
    }

    @FXML
    private void handleAjouter() {
        Dialog<Consultation> dialog = creerDialog(null);
        dialog.showAndWait().ifPresent(c -> {
            try {
                service.enregistrer(
                        c.getDiagnostic(), c.getObservations(),
                        c.getPrescription(), c.getPatient(),
                        c.getMedecin(), c.getRendezVous()
                );
                afficherSucces("Consultation enregistree !");
                chargerConsultations();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void ouvrirFormulaireModification(Consultation c) {
        Dialog<Consultation> dialog = creerDialog(c);
        dialog.showAndWait().ifPresent(cModifie -> {
            try {
                service.modifier(cModifie);
                afficherSucces("Consultation modifiee !");
                chargerConsultations();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void confirmerSuppression(Consultation c) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer la consultation ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                service.supprimer(c.getId());
                afficherSucces("Consultation supprimee !");
                chargerConsultations();
            }
        });
    }

    private void afficherDetails(Consultation c) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Details Consultation");
        alert.setHeaderText("Consultation du " + c.getDate());
        alert.setContentText(
                "Patient      : " + c.getPatient()      + "\n" +
                        "Medecin      : " + c.getMedecin()      + "\n" +
                        "Diagnostic   : " + c.getDiagnostic()   + "\n" +
                        "Observations : " + c.getObservations() + "\n" +
                        "Prescription : " + c.getPrescription()
        );
        alert.showAndWait();
    }

    private Dialog<Consultation> creerDialog(Consultation consultation) {
        Dialog<Consultation> dialog = new Dialog<>();
        dialog.setTitle(consultation == null ?
                "Nouvelle consultation" : "Modifier consultation");

        ComboBox<Patient>     patientCombo  = new ComboBox<>(
                FXCollections.observableArrayList(patientService.listerTous()));
        ComboBox<Utilisateur> medecinCombo  = new ComboBox<>(
                FXCollections.observableArrayList(medecinService.listerMedecins()));
        ComboBox<RendezVous>  rvCombo       = new ComboBox<>(
                FXCollections.observableArrayList(rvService.listerTous()));
        TextArea diagnosticArea   = new TextArea();
        TextArea observationsArea = new TextArea();
        TextArea prescriptionArea = new TextArea();

        diagnosticArea.setPrefRowCount(3);
        observationsArea.setPrefRowCount(3);
        prescriptionArea.setPrefRowCount(3);

        if (consultation != null) {
            patientCombo.setValue(consultation.getPatient());
            medecinCombo.setValue(consultation.getMedecin());
            rvCombo.setValue(consultation.getRendezVous());
            diagnosticArea.setText(consultation.getDiagnostic());
            observationsArea.setText(consultation.getObservations());
            prescriptionArea.setText(consultation.getPrescription());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Patient *"),     0, 0); grid.add(patientCombo,     1, 0);
        grid.add(new Label("Medecin *"),     0, 1); grid.add(medecinCombo,     1, 1);
        grid.add(new Label("Rendez-vous *"), 0, 2); grid.add(rvCombo,          1, 2);
        grid.add(new Label("Diagnostic *"),  0, 3); grid.add(diagnosticArea,   1, 3);
        grid.add(new Label("Observations"),  0, 4); grid.add(observationsArea, 1, 4);
        grid.add(new Label("Prescription"),  0, 5); grid.add(prescriptionArea, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Consultation c = consultation != null ?
                        consultation : new Consultation();
                c.setPatient(patientCombo.getValue());
                c.setMedecin(medecinCombo.getValue());
                c.setRendezVous(rvCombo.getValue());
                c.setDiagnostic(diagnosticArea.getText().trim());
                c.setObservations(observationsArea.getText().trim());
                c.setPrescription(prescriptionArea.getText().trim());
                return c;
            }
            return null;
        });

        return dialog;
    }

    private void afficherSucces(String msg) {
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText("OK " + msg);
    }

    private void afficherErreur(String msg) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText("ERREUR " + msg);
    }
}