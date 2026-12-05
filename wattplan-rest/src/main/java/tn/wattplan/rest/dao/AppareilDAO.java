package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import tn.wattplan.commun.Appareil;

import java.util.List;

/**
 * DAO des appareils : CRUD complet + liste des appareils d'un foyer.
 */
public class AppareilDAO {

    public void save(Appareil appareil) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            em.persist(appareil);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Appareil> findAll() {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery("SELECT a FROM Appareil a ORDER BY a.id", Appareil.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Appareil findById(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.find(Appareil.class, id);
        } finally {
            em.close();
        }
    }

    /** Appareils d'un foyer donné (pour la simulation depuis la base). */
    public List<Appareil> findByFoyer(Long foyerId) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery(
                            "SELECT a FROM Appareil a WHERE a.foyerId = :fid ORDER BY a.id",
                            Appareil.class)
                    .setParameter("fid", foyerId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public boolean update(Appareil appareil) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            if (em.find(Appareil.class, appareil.getId()) == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.merge(appareil);
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }

    public boolean delete(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            Appareil appareil = em.find(Appareil.class, id);
            if (appareil == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(appareil);
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }
}
