package com.bibliotheque.gestion_clinique.service;

import com.bibliotheque.gestion_clinique.modele.Consultation;
import com.bibliotheque.gestion_clinique.modele.Facture;
import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.enums.StatutPaiement;
import com.bibliotheque.gestion_clinique.repository.FactureRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class FactureService {

    private final FactureRepository repository = new FactureRepository();

    // Générer une facture
    public Facture generer(Double montant, String modePaiement,
                           Patient patient, Consultation consultation) {
        if (montant == null || montant <= 0)
            throw new IllegalArgumentException("Le montant est invalide !");
        if (patient == null)
            throw new IllegalArgumentException("Le patient est obligatoire !");
        if (consultation == null)
            throw new IllegalArgumentException("La consultation est obligatoire !");

        Facture f = new Facture(
                LocalDate.now(), montant, modePaiement,
                patient, consultation
        );
        repository.save(f);
        return f;
    }

    // Marquer comme payé
    public void marquerPaye(Long id) {
        Optional<Facture> opt = repository.findById(id);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Facture introuvable !");

        Facture f = opt.get();
        f.setStatut(StatutPaiement.PAYE);
        repository.update(f);
    }

    // Marquer comme non payé
    public void marquerNonPaye(Long id) {
        Optional<Facture> opt = repository.findById(id);
        if (opt.isEmpty())
            throw new IllegalArgumentException("Facture introuvable !");

        Facture f = opt.get();
        f.setStatut(StatutPaiement.NON_PAYE);
        repository.update(f);
    }

    // Modifier une facture
    public void modifier(Facture f) {
        if (f.getMontant() == null || f.getMontant() <= 0)
            throw new IllegalArgumentException("Le montant est invalide !");
        repository.update(f);
    }

    // Supprimer une facture
    public void supprimer(Long id) {
        repository.delete(id);
    }

    // Trouver par ID
    public Optional<Facture> trouverParId(Long id) {
        return repository.findById(id);
    }

    // Lister toutes les factures
    public List<Facture> listerTous() {
        return repository.findAll();
    }

    // Lister par patient
    public List<Facture> listerParPatient(Long patientId) {
        return repository.findByPatient(patientId);
    }

    // Lister par statut
    public List<Facture> listerParStatut(StatutPaiement statut) {
        return repository.findByStatut(statut);
    }
}