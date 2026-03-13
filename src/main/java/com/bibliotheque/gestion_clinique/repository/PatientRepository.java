package com.bibliotheque.gestion_clinique.repository;

import com.bibliotheque.gestion_clinique.modele.Patient;
import com.bibliotheque.gestion_clinique.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class PatientRepository {

    public void save(Patient p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Patient p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Patient p = em.find(Patient.class, id);
            if (p != null) em.remove(p);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Patient> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Patient.class, id));
        } finally {
            em.close();
        }
    }

    public List<Patient> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT p FROM Patient p ORDER BY p.nom", Patient.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Patient> rechercher(String motCle) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String kw = "%" + motCle.toLowerCase() + "%";
            return em.createQuery(
                            "SELECT p FROM Patient p WHERE " +
                                    "LOWER(p.nom) LIKE :kw OR " +
                                    "LOWER(p.prenom) LIKE :kw OR " +
                                    "p.telephone LIKE :kw",
                            Patient.class)
                    .setParameter("kw", kw)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}