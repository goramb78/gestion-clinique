package com.bibliotheque.gestion_clinique.service;

import com.bibliotheque.gestion_clinique.modele.Consultation;
import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.RendezVous;
import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.StatutRendezVous;
import com.bibliotheque.gestion_clinique.repository.ConsultationRepository;
import com.bibliotheque.gestion_clinique.repository.RendezVousRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ConsultationService {

    private final ConsultationRepository repository   = new ConsultationRepository();
    private final RendezVousRepository   rvRepository = new RendezVousRepository();

    // Enregistrer une consultation
    public void enregistrer(String diagnostic, String observations,
                            String prescription, Patient patient,
                            Utilisateur medecin, RendezVous rendezVous) {
        // Validation
        if (diagnostic == null || diagnostic.isEmpty())
            throw new IllegalArgumentException("Le diagnostic est obligatoire !");
        if (patient == null)
            throw new IllegalArgumentException("Le patient est obligatoire !");
        if (medecin == null)
            throw new IllegalArgumentException("Le médecin est obligatoire !");
        if (rendezVous == null)
            throw new IllegalArgumentException("Le rendez-vous est obligatoire !");

        // Créer la consultation
        Consultation c = new Consultation(
                LocalDate.now(), diagnostic, observations,
                prescription, patient, medecin, rendezVous
        );
        repository.save(c);

        // Marquer le rendez-vous comme TERMINE
        rendezVous.setStatut(StatutRendezVous.TERMINE);
        rvRepository.update(rendezVous);
    }

    // Modifier une consultation
    public void modifier(Consultation c) {
        if (c.getDiagnostic() == null || c.getDiagnostic().isEmpty())
            throw new IllegalArgumentException("Le diagnostic est obligatoire !");
        repository.update(c);
    }

    // Supprimer une consultation
    public void supprimer(Long id) {
        repository.delete(id);
    }

    // Trouver par ID
    public Optional<Consultation> trouverParId(Long id) {
        return repository.findById(id);
    }

    // Lister toutes les consultations
    public List<Consultation> listerTous() {
        return repository.findAll();
    }

    // Lister par patient
    public List<Consultation> listerParPatient(Long patientId) {
        return repository.findByPatient(patientId);
    }

    // Lister par médecin
    public List<Consultation> listerParMedecin(Long medecinId) {
        return repository.findByMedecin(medecinId);
    }
}