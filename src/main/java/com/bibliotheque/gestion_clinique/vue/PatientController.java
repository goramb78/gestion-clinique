package com.bibliotheque.gestion_clinique.vue;

import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.enums.Sexe;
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

public class PatientController implements Initializable {

    @FXML private TextField             searchField;
    @FXML private TableView<Patient>    patientsTable;
    @FXML private TableColumn<Patient, Long>      colId;
    @FXML private TableColumn<Patient, String>    colNom;
    @FXML private TableColumn<Patient, String>    colPrenom;
    @FXML private TableColumn<Patient, LocalDate> colDateNaissance;
    @FXML private TableColumn<Patient, Sexe>      colSexe;
    @FXML private TableColumn<Patient, String>    colTelephone;
    @FXML private TableColumn<Patient, String>    colGroupeSanguin;
    @FXML private TableColumn<Patient, Void>      colActions;
    @FXML private Label                           messageLabel;

    private final PatientService service = new PatientService();
    private ObservableList<Patient> patientsList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerPatients();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colDateNaissance.setCellValueFactory(new PropertyValueFactory<>("dateNaissance"));
        colSexe.setCellValueFactory(new PropertyValueFactory<>("sexe"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colGroupeSanguin.setCellValueFactory(new PropertyValueFactory<>("groupeSanguin"));

        // Colonne Actions avec boutons Modifier et Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("✏️");
            private final Button btnSupprimer = new Button("🗑️");
            private final HBox   hbox         = new HBox(5, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle("-fx-background-color: #f39c12; -fx-cursor: hand;");
                btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-cursor: hand;");

                btnModifier.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    ouvrirFormulaireModification(p);
                });

                btnSupprimer.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    confirmerSuppression(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }

    private void chargerPatients() {
        List<Patient> patients = service.listerTous();
        patientsList = FXCollections.observableArrayList(patients);
        patientsTable.setItems(patientsList);
    }

    @FXML
    private void handleRechercher() {
        String motCle = searchField.getText().trim();
        List<Patient> resultats = service.rechercher(motCle);
        patientsList = FXCollections.observableArrayList(resultats);
        patientsTable.setItems(patientsList);
    }

    @FXML
    private void handleAjouter() {
        Dialog<Patient> dialog = creerDialogPatient(null);
        dialog.showAndWait().ifPresent(p -> {
            try {
                service.ajouter(
                        p.getNom(), p.getPrenom(), p.getDateNaissance(),
                        p.getSexe(), p.getTelephone(), p.getAdresse(),
                        p.getGroupeSanguin(), p.getAntecedentsMedicaux()
                );
                afficherSucces("Patient ajouté avec succès !");
                chargerPatients();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void ouvrirFormulaireModification(Patient p) {
        Dialog<Patient> dialog = creerDialogPatient(p);
        dialog.showAndWait().ifPresent(patientModifie -> {
            try {
                service.modifier(patientModifie);
                afficherSucces("Patient modifié avec succès !");
                chargerPatients();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void confirmerSuppression(Patient p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Supprimer le patient ?");
        alert.setContentText("Voulez-vous supprimer " + p + " ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                service.supprimer(p.getId());
                afficherSucces("Patient supprimé !");
                chargerPatients();
            }
        });
    }

    private Dialog<Patient> creerDialogPatient(Patient patient) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(patient == null ? "Ajouter un patient" : "Modifier un patient");

        // Champs du formulaire
        TextField     nomField        = new TextField();
        TextField     prenomField     = new TextField();
        DatePicker    dateNaissancePicker = new DatePicker();
        ComboBox<Sexe> sexeCombo      = new ComboBox<>(
                FXCollections.observableArrayList(Sexe.values()));
        TextField     telephoneField  = new TextField();
        TextField     adresseField    = new TextField();
        TextField     groupeField     = new TextField();
        TextArea      antecedentsArea = new TextArea();
        antecedentsArea.setPrefRowCount(3);

        // Pré-remplir si modification
        if (patient != null) {
            nomField.setText(patient.getNom());
            prenomField.setText(patient.getPrenom());
            dateNaissancePicker.setValue(patient.getDateNaissance());
            sexeCombo.setValue(patient.getSexe());
            telephoneField.setText(patient.getTelephone());
            adresseField.setText(patient.getAdresse());
            groupeField.setText(patient.getGroupeSanguin());
            antecedentsArea.setText(patient.getAntecedentsMedicaux());
        }

        // Mise en page
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Nom *"),              0, 0); grid.add(nomField,            1, 0);
        grid.add(new Label("Prénom *"),           0, 1); grid.add(prenomField,         1, 1);
        grid.add(new Label("Date naissance *"),   0, 2); grid.add(dateNaissancePicker, 1, 2);
        grid.add(new Label("Sexe *"),             0, 3); grid.add(sexeCombo,           1, 3);
        grid.add(new Label("Téléphone *"),        0, 4); grid.add(telephoneField,      1, 4);
        grid.add(new Label("Adresse"),            0, 5); grid.add(adresseField,        1, 5);
        grid.add(new Label("Groupe sanguin"),     0, 6); grid.add(groupeField,         1, 6);
        grid.add(new Label("Antécédents"),        0, 7); grid.add(antecedentsArea,     1, 7);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Patient p = patient != null ? patient : new Patient();
                p.setNom(nomField.getText().trim());
                p.setPrenom(prenomField.getText().trim());
                p.setDateNaissance(dateNaissancePicker.getValue());
                p.setSexe(sexeCombo.getValue());
                p.setTelephone(telephoneField.getText().trim());
                p.setAdresse(adresseField.getText().trim());
                p.setGroupeSanguin(groupeField.getText().trim());
                p.setAntecedentsMedicaux(antecedentsArea.getText().trim());
                return p;
            }
            return null;
        });

        return dialog;
    }

    private void afficherSucces(String msg) {
        messageLabel.setStyle("-fx-text-fill: green;");
        messageLabel.setText(" " + msg);
    }

    private void afficherErreur(String msg) {
        messageLabel.setStyle("-fx-text-fill: red;");
        messageLabel.setText(" " + msg);
    }
}