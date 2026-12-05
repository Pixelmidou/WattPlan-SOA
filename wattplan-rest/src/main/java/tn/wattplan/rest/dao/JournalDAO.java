package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import tn.wattplan.commun.JournalCoupure;

import java.util.List;

/**
 * DAO du journal des coupures déclarées : CRUD complet.
 */
public class JournalDAO {

    public void save(JournalCoupure coupure) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            em.persist(coupure);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<JournalCoupure> findAll() {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery(
                            "SELECT c FROM JournalCoupure c ORDER BY c.dateCoupure DESC, c.heureDebut",
                            JournalCoupure.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<JournalCoupure> findByFoyer(Long foyerId) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.createQuery(
                            "SELECT c FROM JournalCoupure c WHERE c.foyerId = :fid "
                                    + "ORDER BY c.dateCoupure DESC", JournalCoupure.class)
                    .setParameter("fid", foyerId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public JournalCoupure findById(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.find(JournalCoupure.class, id);
        } finally {
            em.close();
        }
    }

    public boolean update(JournalCoupure coupure) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            if (em.find(JournalCoupure.class, coupure.getId()) == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.merge(coupure);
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
            JournalCoupure coupure = em.find(JournalCoupure.class, id);
            if (coupure == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(coupure);
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }
}
