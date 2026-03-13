package com.bibliotheque.gestion_clinique.modele;

import com.bibliotheque.gestion_clinique.modele.enums.Role;
import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @OneToMany(mappedBy = "medecin", cascade = CascadeType.ALL)
    private List<RendezVous> rendezVous;

    @OneToMany(mappedBy = "medecin", cascade = CascadeType.ALL)
    private List<Consultation> consultations;

    // Constructeurs
    public Utilisateur() {}

    public Utilisateur(String nom, String prenom, String email,
                       String motDePasse, Role role) {
        this.nom        = nom;
        this.prenom     = prenom;
        this.email      = email;
        this.motDePasse = motDePasse;
        this.role       = role;
    }

    // Getters Et Setters
    public Long getId()                    { return id; }
    public void setId(Long id)             { this.id = id; }

    public String getNom()                 { return nom; }
    public void setNom(String nom)         { this.nom = nom; }

    public String getPrenom()              { return prenom; }
    public void setPrenom(String prenom)   { this.prenom = prenom; }

    public String getEmail()               { return email; }
    public void setEmail(String email)     { this.email = email; }

    public String getMotDePasse()          { return motDePasse; }
    public void setMotDePasse(String mdp)  { this.motDePasse = mdp; }

    public Role getRole()                  { return role; }
    public void setRole(Role role)         { this.role = role; }

    public List<RendezVous> getRendezVous()             { return rendezVous; }
    public void setRendezVous(List<RendezVous> rv)      { this.rendezVous = rv; }

    public List<Consultation> getConsultations()        { return consultations; }
    public void setConsultations(List<Consultation> cs) { this.consultations = cs; }

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + role + ")";
    }
}