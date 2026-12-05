package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import tn.wattplan.commun.SourceSecours;

/**
 * DAO de la source de secours.
 * Chaque foyer possède au plus UNE source : on la retrouve par foyerId.
 */
public class SourceSecoursDAO {

    public void save(SourceSecours source) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            em.persist(source);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public SourceSecours findByFoyer(Long foyerId) {
        EntityManager em = Persistance.ouvrir();
        try {
            // getResultList() : on prend la première source trouvée (0 ou 1)
            var liste = em.createQuery(
                            "SELECT s FROM SourceSecours s WHERE s.foyerId = :fid",
                            SourceSecours.class)
                    .setParameter("fid", foyerId)
                    .getResultList();
            return liste.isEmpty() ? null : liste.get(0);
        } finally {
            em.close();
        }
    }

    public SourceSecours findById(Long id) {
        EntityManager em = Persistance.ouvrir();
        try {
            return em.find(SourceSecours.class, id);
        } finally {
            em.close();
        }
    }

    public boolean update(SourceSecours source) {
        EntityManager em = Persistance.ouvrir();
        try {
            em.getTransaction().begin();
            if (em.find(SourceSecours.class, source.getId()) == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.merge(source);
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
            SourceSecours source = em.find(SourceSecours.class, id);
            if (source == null) {
                em.getTransaction().rollback();
                return false;
            }
            em.remove(source);
            em.getTransaction().commit();
            return true;
        } finally {
            em.close();
        }
    }
}
