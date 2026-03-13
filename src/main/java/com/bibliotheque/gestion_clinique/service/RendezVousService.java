package com.bibliotheque.gestion_clinique.service;

import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.RendezVous;
import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.modele.enums.StatutRendezVous;
import com.bibliotheque.gestion_clinique.repository.RendezVousRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RendezVousService {

    private final RendezVousRepository repository = new RendezVousRepository();

    public void planifier(LocalDateTime dateHeure, String motif,
                          Patient patient, Utilisateur medecin) {
        if (dateHeure == null)
            throw new IllegalArgumentException("La date est obligatoire !");
        if (patient == null)
            throw new IllegalArgumentException("Le patient est obligatoire !");
        if (medecin == null)
            throw new IllegalArgumentException("Le medecin est obligatoire !");
        if (repository.existeConflitHoraire(medecin, dateHeure, null))
            throw new IllegalArgumentException(
                    "Le medecin a deja un rendez-vous a cet horaire !");

        RendezVous rv = new RendezVous(dateHeure, motif, patient, medecin);
        repository.save(rv);
    }

    public void modifier(RendezVous rv) {
        if (repository.existeConflitHoraire(
                rv.getMedecin(), rv.getDateHeure(), rv.getId()))
            throw new IllegalArgumentException(
                    "Le medecin a deja un rendez-vous a cet horaire !");
        repository.update(rv);
    }

    public void annuler(Long id) {
        Optional<RendezVous> opt = repository.findById(id);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Rendez-vous introuvable !");
        RendezVous rv = opt.get();
        rv.setStatut(StatutRendezVous.ANNULE);
        repository.update(rv);
    }

    public void terminer(Long id) {
        Optional<RendezVous> opt = repository.findById(id);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Rendez-vous introuvable !");
        RendezVous rv = opt.get();
        rv.setStatut(StatutRendezVous.TERMINE);
        repository.update(rv);
    }

    public List<RendezVous> listerTous() {
        return repository.findAll();
    }

    public List<RendezVous> listerDuJour() {
        return repository.findByDate(LocalDate.now());
    }

    public List<RendezVous> listerParMedecin(Utilisateur medecin) {
        return repository.findByMedecin(medecin);
    }

    public Optional<RendezVous> trouverParId(Long id) {
        return repository.findById(id);
    }
}