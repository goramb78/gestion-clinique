package com.bibliotheque.gestion_clinique.modele;

import com.bibliotheque.gestion_clinique.modele.enums.StatutRendezVous;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "rendez_vous")
public class RendezVous {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutRendezVous statut = StatutRendezVous.PROGRAMME;

    private String motif;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "medecin_id", nullable = false)
    private Utilisateur medecin;

    @OneToOne(mappedBy = "rendezVous", cascade = CascadeType.ALL)
    private Consultation consultation;

    // Constructeurs
    public RendezVous() {}

    public RendezVous(LocalDateTime dateHeure, String motif,
                      Patient patient, Utilisateur medecin) {
        this.dateHeure = dateHeure;
        this.motif     = motif;
        this.patient   = patient;
        this.medecin   = medecin;
        this.statut    = StatutRendezVous.PROGRAMME;
    }

    // Getters & Setters
    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }

    public LocalDateTime getDateHeure()         { return dateHeure; }
    public void setDateHeure(LocalDateTime dh)  { this.dateHeure = dh; }

    public StatutRendezVous getStatut()         { return statut; }
    public void setStatut(StatutRendezVous s)   { this.statut = s; }

    public String getMotif()                    { return motif; }
    public void setMotif(String motif)          { this.motif = motif; }

    public Patient getPatient()                 { return patient; }
    public void setPatient(Patient patient)     { this.patient = patient; }

    public Utilisateur getMedecin()             { return medecin; }
    public void setMedecin(Utilisateur m)       { this.medecin = m; }

    public Consultation getConsultation()       { return consultation; }
    public void setConsultation(Consultation c) { this.consultation = c; }

    @Override
    public String toString() {
        return "RDV - " + patient + " avec Dr." + medecin +
                " le " + dateHeure;
    }
}