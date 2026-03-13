package com.bibliotheque.gestion_clinique.modele;

import com.bibliotheque.gestion_clinique.modele.enums.Sexe;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "patients")
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private LocalDate dateNaissance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Sexe sexe;

    @Column(nullable = false, unique = true)
    private String telephone;

    private String adresse;

    private String groupeSanguin;

    @Column(columnDefinition = "TEXT")
    private String antecedentsMedicaux;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<RendezVous> rendezVous;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<Consultation> consultations;

    @OneToMany(mappedBy = "patient", cascade = CascadeType.ALL)
    private List<Facture> factures;

    // Constructeurs
    public Patient() {}

    public Patient(String nom, String prenom, LocalDate dateNaissance,
                   Sexe sexe, String telephone, String adresse,
                   String groupeSanguin, String antecedentsMedicaux) {
        this.nom                 = nom;
        this.prenom              = prenom;
        this.dateNaissance       = dateNaissance;
        this.sexe                = sexe;
        this.telephone           = telephone;
        this.adresse             = adresse;
        this.groupeSanguin       = groupeSanguin;
        this.antecedentsMedicaux = antecedentsMedicaux;
    }

    // Getters & Setters
    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }

    public String getNom()                        { return nom; }
    public void setNom(String nom)                { this.nom = nom; }

    public String getPrenom()                     { return prenom; }
    public void setPrenom(String prenom)          { this.prenom = prenom; }

    public LocalDate getDateNaissance()           { return dateNaissance; }
    public void setDateNaissance(LocalDate dn)    { this.dateNaissance = dn; }

    public Sexe getSexe()                         { return sexe; }
    public void setSexe(Sexe sexe)                { this.sexe = sexe; }

    public String getTelephone()                  { return telephone; }
    public void setTelephone(String telephone)    { this.telephone = telephone; }

    public String getAdresse()                    { return adresse; }
    public void setAdresse(String adresse)        { this.adresse = adresse; }

    public String getGroupeSanguin()              { return groupeSanguin; }
    public void setGroupeSanguin(String gs)       { this.groupeSanguin = gs; }

    public String getAntecedentsMedicaux()        { return antecedentsMedicaux; }
    public void setAntecedentsMedicaux(String am) { this.antecedentsMedicaux = am; }

    public List<RendezVous> getRendezVous()             { return rendezVous; }
    public void setRendezVous(List<RendezVous> rv)      { this.rendezVous = rv; }

    public List<Consultation> getConsultations()        { return consultations; }
    public void setConsultations(List<Consultation> cs) { this.consultations = cs; }

    public List<Facture> getFactures()            { return factures; }
    public void setFactures(List<Facture> f)      { this.factures = f; }

    @Override
    public String toString() {
        return prenom + " " + nom;
    }
}