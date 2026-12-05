package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import tn.wattplan.commun.Foyer;

import java.util.List;

/**
 * DAO du foyer : CREATE (save), READ (findAll / findById), UPDATE, DELETE.
 * Chaque méthode ouvre un EntityManager, travaille dans une transaction
 * puis referme la connexion (voir le cours "CRUD avec JPA").
 */
public class FoyerDAO {

    public void save(Foyer foyer) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            em.persist(foyer);              // INSERT
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Foyer> findAll() {
        EntityManager em = Persistance.ouvrir();
        try {
            // Langage JPQL : équivalent de SELECT * FROM foyer
            return em.createQuery("SELECT f FROM Foyer f ORDER BY f.id", Foyer.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Foyer findById(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.find(Foyer.class, id);   // SELECT ... WHERE id = ?
        } finally {
            em.close();
        }
    }

    /** Met à jour un foyer existant. Renvoie false si l'identifiant n'existe pas. */
    public boolean update(Foyer foyer) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            if (em.find(Foyer.class, foyer.getId()) == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.merge(foyer);                   // UPDATE
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }

    /** Supprime un foyer. Renvoie false si l'identifiant n'existe pas. */
    public boolean delete(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            Foyer foyer = em.find(Foyer.class, id);
            if (foyer == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(foyer);                  // DELETE
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }

    /** Y a-t-il des appareils rattachés à ce foyer ? */
    public long nombreAppareils(Long foyerId) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery(
                            "SELECT COUNT(a) FROM Appareil a WHERE a.foyerId = :fid", Long.class)
                    .setParameter("fid", foyerId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /** Y a-t-il des coupures du journal rattachées à ce foyer ? */
    public long nombreCoupures(Long foyerId) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery(
                            "SELECT COUNT(c) FROM JournalCoupure c WHERE c.foyerId = :fid", Long.class)
                    .setParameter("fid", foyerId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }
}
