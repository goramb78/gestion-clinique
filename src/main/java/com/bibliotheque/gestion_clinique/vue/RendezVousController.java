package com.bibliotheque.gestion_clinique.vue;
import com.bibliotheque.gestion_clinique.service.RendezVousService;
import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.RendezVous;
import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.StatutRendezVous;
import com.bibliotheque.gestion_clinique.service.PatientService;
import com.bibliotheque.gestion_clinique.service.UtilisateurService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.ResourceBundle;

public class RendezVousController implements Initializable {

    @FXML private DatePicker                  datePicker;
    @FXML private TableView<RendezVous>       rendezVousTable;
    @FXML private TableColumn<RendezVous, Long>              colId;
    @FXML private TableColumn<RendezVous, String>            colPatient;
    @FXML private TableColumn<RendezVous, String>            colMedecin;
    @FXML private TableColumn<RendezVous, LocalDateTime>     colDateHeure;
    @FXML private TableColumn<RendezVous, String>            colMotif;
    @FXML private TableColumn<RendezVous, StatutRendezVous>  colStatut;
    @FXML private TableColumn<RendezVous, Void>              colActions;
    @FXML private Label                                      messageLabel;

    private final RendezVousService  service         = new RendezVousService();
    private final PatientService     patientService  = new PatientService();
    private final UtilisateurService medecinService  = new UtilisateurService();

    private ObservableList<RendezVous> rendezVousList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        chargerTous();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDateHeure.setCellValueFactory(new PropertyValueFactory<>("dateHeure"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));

        // Colonne Patient
        colPatient.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getPatient().toString()
                )
        );

        // Colonne Médecin
        colMedecin.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMedecin().toString()
                )
        );

        // Colonne Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("✏");
            private final Button btnAnnuler   = new Button("");
            private final Button btnTerminer  = new Button("");
            private final HBox   hbox = new HBox(5,
                    btnModifier, btnAnnuler, btnTerminer);

            {
                btnModifier.setStyle(
                        "-fx-background-color: #f39c12; -fx-cursor: hand;");
                btnAnnuler.setStyle(
                        "-fx-background-color: #e74c3c; -fx-cursor: hand;");
                btnTerminer.setStyle(
                        "-fx-background-color: #27ae60; -fx-cursor: hand;");

                btnModifier.setOnAction(e -> {
                    RendezVous rv = getTableView().getItems().get(getIndex());
                    ouvrirFormulaireModification(rv);
                });

                btnAnnuler.setOnAction(e -> {
                    RendezVous rv = getTableView().getItems().get(getIndex());
                    confirmerAnnulation(rv);
                });

                btnTerminer.setOnAction(e -> {
                    RendezVous rv = getTableView().getItems().get(getIndex());
                    service.terminer(rv.getId());
                    afficherSucces("Rendez-vous terminé !");
                    chargerTous();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hbox);
            }
        });
    }

    private void chargerTous() {
        List<RendezVous> liste = service.listerTous();
        rendezVousList = FXCollections.observableArrayList(liste);
        rendezVousTable.setItems(rendezVousList);
    }

    @FXML
    private void handleAujourdhui() {
        List<RendezVous> liste = service.listerDuJour();
        rendezVousList = FXCollections.observableArrayList(liste);
        rendezVousTable.setItems(rendezVousList);
    }

    @FXML
    private void handleTous() {
        chargerTous();
    }

    @FXML
    private void handleAjouter() {
        Dialog<RendezVous> dialog = creerDialog(null);
        dialog.showAndWait().ifPresent(rv -> {
            try {
                service.planifier(
                        rv.getDateHeure(), rv.getMotif(),
                        rv.getPatient(), rv.getMedecin()
                );
                afficherSucces("Rendez-vous planifié !");
                chargerTous();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void ouvrirFormulaireModification(RendezVous rv) {
        Dialog<RendezVous> dialog = creerDialog(rv);
        dialog.showAndWait().ifPresent(rvModifie -> {
            try {
                service.modifier(rvModifie);
                afficherSucces("Rendez-vous modifié !");
                chargerTous();
            } catch (Exception e) {
                afficherErreur(e.getMessage());
            }
        });
    }

    private void confirmerAnnulation(RendezVous rv) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation");
        alert.setHeaderText("Annuler le rendez-vous ?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                service.annuler(rv.getId());
                afficherSucces("Rendez-vous annulé !");
                chargerTous();
            }
        });
    }

    private Dialog<RendezVous> creerDialog(RendezVous rv) {
        Dialog<RendezVous> dialog = new Dialog<>();
        dialog.setTitle(rv == null ? "Nouveau rendez-vous" : "Modifier rendez-vous");

        // Champs
        ComboBox<Patient>     patientCombo = new ComboBox<>(
                FXCollections.observableArrayList(patientService.listerTous()));
        ComboBox<Utilisateur> medecinCombo = new ComboBox<>(
                FXCollections.observableArrayList(medecinService.listerMedecins()));
        DatePicker            datePicker   = new DatePicker();
        ComboBox<String>      heureCombo   = new ComboBox<>(
                FXCollections.observableArrayList(
                        "08:00","08:30","09:00","09:30","10:00","10:30",
                        "11:00","11:30","14:00","14:30","15:00","15:30",
                        "16:00","16:30","17:00","17:30"
                ));
        TextField motifField = new TextField();

        // Pré-remplir si modification
        if (rv != null) {
            patientCombo.setValue(rv.getPatient());
            medecinCombo.setValue(rv.getMedecin());
            datePicker.setValue(rv.getDateHeure().toLocalDate());
            heureCombo.setValue(rv.getDateHeure()
                    .toLocalTime().toString().substring(0, 5));
            motifField.setText(rv.getMotif());
        }

        // Mise en page
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Patient *"),  0, 0); grid.add(patientCombo, 1, 0);
        grid.add(new Label("Médecin *"),  0, 1); grid.add(medecinCombo, 1, 1);
        grid.add(new Label("Date *"),     0, 2); grid.add(datePicker,   1, 2);
        grid.add(new Label("Heure *"),    0, 3); grid.add(heureCombo,   1, 3);
        grid.add(new Label("Motif"),      0, 4); grid.add(motifField,   1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                RendezVous r = rv != null ? rv : new RendezVous();
                r.setPatient(patientCombo.getValue());
                r.setMedecin(medecinCombo.getValue());
                LocalDate date   = datePicker.getValue();
                LocalTime heure  = LocalTime.parse(heureCombo.getValue());
                r.setDateHeure(LocalDateTime.of(date, heure));
                r.setMotif(motifField.getText().trim());
                return r;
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