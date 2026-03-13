package com.bibliotheque.gestion_clinique.repository;

import com.bibliotheque.gestion_clinique.modele.RendezVous;
import com.bibliotheque.gestion_clinique.modele.Utilisateur;
import com.bibliotheque.gestion_clinique.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class RendezVousRepository {

    public void save(RendezVous rv) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(rv);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void update(RendezVous rv) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(rv);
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
            RendezVous rv = em.find(RendezVous.class, id);
            if (rv != null) em.remove(rv);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<RendezVous> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(RendezVous.class, id));
        } finally {
            em.close();
        }
    }

    public List<RendezVous> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT rv FROM RendezVous rv ORDER BY rv.dateHeure",
                            RendezVous.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Rendez-vous du jour
    public List<RendezVous> findByDate(LocalDate date) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            LocalDateTime debut = date.atStartOfDay();
            LocalDateTime fin   = date.atTime(23, 59, 59);
            return em.createQuery(
                            "SELECT rv FROM RendezVous rv " +
                                    "WHERE rv.dateHeure BETWEEN :debut AND :fin " +
                                    "ORDER BY rv.dateHeure", RendezVous.class)
                    .setParameter("debut", debut)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Rendez-vous par médecin
    public List<RendezVous> findByMedecin(Utilisateur medecin) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT rv FROM RendezVous rv " +
                                    "WHERE rv.medecin = :medecin " +
                                    "ORDER BY rv.dateHeure", RendezVous.class)
                    .setParameter("medecin", medecin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    // Vérification du  conflit d'horaire
    public boolean existeConflitHoraire(Utilisateur medecin,
                                        LocalDateTime dateHeure,
                                        Long excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String query = "SELECT COUNT(rv) FROM RendezVous rv " +
                    "WHERE rv.medecin = :medecin " +
                    "AND rv.dateHeure = :dh " +
                    "AND rv.statut != 'ANNULE'";
            if (excludeId != null) query += " AND rv.id != :excludeId";

            var q = em.createQuery(query, Long.class)
                    .setParameter("medecin", medecin)
                    .setParameter("dh", dateHeure);
            if (excludeId != null) q.setParameter("excludeId", excludeId);

            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }
}