package com.bibliotheque.gestion_clinique.service;

import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.modele.enums.Sexe;
import com.bibliotheque.gestion_clinique.repository.PatientRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PatientService {

    private final PatientRepository repository = new PatientRepository();

    // Ajouter un patient
    public void ajouter(String nom, String prenom, LocalDate dateNaissance,
                        Sexe sexe, String telephone, String adresse,
                        String groupeSanguin, String antecedentsMedicaux) {
        if (nom == null || nom.isEmpty())
            throw new IllegalArgumentException("Le nom est obligatoire !");
        if (prenom == null || prenom.isEmpty())
            throw new IllegalArgumentException("Le prenom est obligatoire !");
        if (telephone == null || telephone.isEmpty())
            throw new IllegalArgumentException("Le telephone est obligatoire !");

        Patient p = new Patient(nom, prenom, dateNaissance, sexe,
                telephone, adresse, groupeSanguin,
                antecedentsMedicaux);
        repository.save(p);
    }

    // Modifier un patient
    public void modifier(Patient p) {
        if (p.getNom() == null || p.getNom().isEmpty())
            throw new IllegalArgumentException("Le nom est obligatoire !");
        repository.update(p);
    }

    // Supprimer un patient
    public void supprimer(Long id) {
        repository.delete(id);
    }

    // Trouver un patient par ID
    public Optional<Patient> trouverParId(Long id) {
        return repository.findById(id);
    }

    // Lister tous les patients
    public List<Patient> listerTous() {
        return repository.findAll();
    }

    // Rechercher un patient
    public List<Patient> rechercher(String motCle) {
        if (motCle == null || motCle.isEmpty())
            return repository.findAll();
        return repository.rechercher(motCle);
    }
}