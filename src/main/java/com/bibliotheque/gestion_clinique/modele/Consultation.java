package com.bibliotheque.gestion_clinique.modele;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "consultations")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(columnDefinition = "TEXT")
    private String diagnostic;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @Column(columnDefinition = "TEXT")
    private String prescription;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "medecin_id", nullable = false)
    private Utilisateur medecin;

    @OneToOne
    @JoinColumn(name = "rendez_vous_id", nullable = false)
    private RendezVous rendezVous;

    @OneToOne(mappedBy = "consultation", cascade = CascadeType.ALL)
    private Facture facture;

    // Les Constructeurs
    public Consultation() {}

    public Consultation(LocalDate date, String diagnostic,
                        String observations, String prescription,
                        Patient patient, Utilisateur medecin,
                        RendezVous rendezVous) {
        this.date         = date;
        this.diagnostic   = diagnostic;
        this.observations = observations;
        this.prescription = prescription;
        this.patient      = patient;
        this.medecin      = medecin;
        this.rendezVous   = rendezVous;
    }

    // Getters Et Setters
    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }

    public LocalDate getDate()                  { return date; }
    public void setDate(LocalDate date)         { this.date = date; }

    public String getDiagnostic()               { return diagnostic; }
    public void setDiagnostic(String d)         { this.diagnostic = d; }

    public String getObservations()             { return observations; }
    public void setObservations(String o)       { this.observations = o; }

    public String getPrescription()             { return prescription; }
    public void setPrescription(String p)       { this.prescription = p; }

    public Patient getPatient()                 { return patient; }
    public void setPatient(Patient patient)     { this.patient = patient; }

    public Utilisateur getMedecin()             { return medecin; }
    public void setMedecin(Utilisateur m)       { this.medecin = m; }

    public RendezVous getRendezVous()           { return rendezVous; }
    public void setRendezVous(RendezVous rv)    { this.rendezVous = rv; }

    public Facture getFacture()                 { return facture; }
    public void setFacture(Facture f)           { this.facture = f; }

    @Override
    public String toString() {
        return "Consultation - " + patient + " le " + date;
    }
}