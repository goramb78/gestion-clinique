package com.bibliotheque.gestion_clinique.repository;

import com.bibliotheque.gestion_clinique.modele.Facture;
import com.bibliotheque.gestion_clinique.modele.enums.StatutPaiement;
import com.bibliotheque.gestion_clinique.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class FactureRepository {

    public void save(Facture f) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(f);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(Facture f) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(f);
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
            Facture f = em.find(Facture.class, id);
            if (f != null) em.remove(f);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Facture> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Facture.class, id));
        } finally {
            em.close();
        }
    }

    public List<Facture> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f ORDER BY f.date DESC",
                            Facture.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Facture> findByPatient(Long patientId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f " +
                                    "WHERE f.patient.id = :pid " +
                                    "ORDER BY f.date DESC",
                            Facture.class)
                    .setParameter("pid", patientId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Facture> findByStatut(StatutPaiement statut) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT f FROM Facture f " +
                                    "WHERE f.statut = :statut " +
                                    "ORDER BY f.date DESC",
                            Facture.class)
                    .setParameter("statut", statut)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}