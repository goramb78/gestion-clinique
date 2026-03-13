package com.bibliotheque.gestion_clinique.modele;

import com.bibliotheque.gestion_clinique.modele.enums.StatutPaiement;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "factures")
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Double montant;

    private String modePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaiement statut = StatutPaiement.NON_PAYE;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @OneToOne
    @JoinColumn(name = "consultation_id", nullable = false)
    private Consultation consultation;

    // Constructeurs
    public Facture() {}

    public Facture(LocalDate date, Double montant, String modePaiement,
                   Patient patient, Consultation consultation) {
        this.date         = date;
        this.montant      = montant;
        this.modePaiement = modePaiement;
        this.patient      = patient;
        this.consultation = consultation;
        this.statut       = StatutPaiement.NON_PAYE;
    }

    // Getters & Setters
    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }

    public LocalDate getDate()                   { return date; }
    public void setDate(LocalDate date)          { this.date = date; }

    public Double getMontant()                   { return montant; }
    public void setMontant(Double montant)       { this.montant = montant; }

    public String getModePaiement()              { return modePaiement; }
    public void setModePaiement(String mp)       { this.modePaiement = mp; }

    public StatutPaiement getStatut()            { return statut; }
    public void setStatut(StatutPaiement statut) { this.statut = statut; }

    public Patient getPatient()                  { return patient; }
    public void setPatient(Patient patient)      { this.patient = patient; }

    public Consultation getConsultation()        { return consultation; }
    public void setConsultation(Consultation c)  { this.consultation = c; }

    @Override
    public String toString() {
        return "Facture - " + patient + " | " + montant + " DH | " + statut;
    }
}