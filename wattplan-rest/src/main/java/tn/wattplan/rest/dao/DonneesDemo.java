package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import tn.wattplan.commun.Appareil;
import tn.wattplan.commun.Foyer;
import tn.wattplan.commun.JournalCoupure;
import tn.wattplan.commun.SourceSecours;
import tn.wattplan.commun.TypeSource;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Remplit la base SQLite avec un jeu de données de démonstration, une seule fois.
 *
 * <p>Au tout premier lancement, le fichier {@code wattplan.db} est vide : Hibernate
 * crée les tables, puis cette classe y insère 3 foyers, 13 appareils, 3 sources de
 * secours et 6 coupures. Aux lancements suivants, la base n'est pas vide et rien
 * n'est inséré : vos propres données sont conservées.</p>
 *
 * <p>Pour repartir de zéro : supprimer le fichier {@code wattplan.db}.</p>
 */
public final class DonneesDemo {

    private DonneesDemo() {
        // classe utilitaire : on ne l'instancie pas
    }

    /** Insère le jeu de démonstration si la table "foyer" est vide. */
    static void initialiserSiBaseVide() {
        EntityManager em = Persistance.ouvrir();
        try {
            Long nbFoyers = em.createQuery("SELECT COUNT(f) FROM Foyer f", Long.class)
                    .getSingleResult();
            if (nbFoyers > 0) {
                return;                       // base déjà remplie : on ne touche à rien
            }

            EntityTransaction tx = em.getTransaction();
            tx.begin();
            creerFoyers(em);
            tx.commit();

        } finally {
            em.close();
        }
    }

    /** Les trois foyers de démonstration, avec leurs appareils, sources et coupures. */
    private static void creerFoyers(EntityManager em) {

        // ---------- Foyer 1 : batterie de 5 kWh, réserve de départ 4,2 kWh ----------
        Foyer f1 = new Foyer("Famille Khabou", "Sfax");
        em.persist(f1);
        em.flush();                            // nécessaire pour obtenir l'identifiant
        long id1 = f1.getId();

        em.persist(new Appareil("Réfrigérateur",    150, 1, 24, 1, id1));
        em.persist(new Appareil("Éclairage LED",     10, 6,  5, 1, id1));
        em.persist(new Appareil("Ventilateur",       45, 2,  8, 2, id1));
        em.persist(new Appareil("Box internet",      12, 1, 24, 2, id1));
        em.persist(new Appareil("Téléviseur",        90, 1,  4, 3, id1));
        em.persist(new Appareil("Machine à laver", 2000, 1,  1, 3, id1));

        SourceSecours s1 = new SourceSecours();
        s1.setType(TypeSource.BATTERIE);
        s1.setReserveMaxKwh(5.0);
        s1.setReserveActuelle(4.2);
        s1.setRendementPourcent(92);
        s1.setPuissanceSourceKw(1.2);
        s1.setFoyerId(id1);
        em.persist(s1);

        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 18), LocalTime.of(7, 0),
                "Sahloul", 120, 2, "Deux heures le matin après une reprise.", id1));
        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 19), LocalTime.of(18, 30),
                "Sahloul", 180, 1, "Coupure du soir.", id1));
        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 22), LocalTime.of(12, 0),
                "Sahloul", 60, 4, "Quatre coupures courtes à midi.", id1));

        // ---------- Foyer 2 : groupe électrogène, réservoir 20 L à 80 % ----------
        Foyer f2 = new Foyer("Famille Lamouchi", "Sfax");
        em.persist(f2);
        em.flush();
        long id2 = f2.getId();

        em.persist(new Appareil("Réfrigérateur",    200, 1, 24, 1, id2));
        em.persist(new Appareil("Pompe à eau",      750, 1,  2, 1, id2));
        em.persist(new Appareil("Climatiseur",     1200, 1,  6, 2, id2));
        em.persist(new Appareil("Fer à repasser",  1000, 1,  1, 3, id2));

        SourceSecours s2 = new SourceSecours();
        s2.setType(TypeSource.GROUPE);
        s2.setReserveActuelle(80);             // pour un groupe : pourcentage du réservoir
        s2.setRendementPourcent(100);
        s2.setCapaciteReservoirLitres(20.0);
        s2.setConsommationLitresHeure(1.5);
        s2.setPuissanceSourceKw(3.0);
        s2.setFoyerId(id2);
        em.persist(s2);

        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 19), LocalTime.of(14, 0),
                "Sakiet Ezzit", 240, 0, null, id2));
        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 20), LocalTime.of(9, 15),
                "Sakiet Ezzit", 90, 3, "Trois reprises très courtes.", id2));

        // ---------- Foyer 3 : aucune source de secours ----------
        Foyer f3 = new Foyer("Famille Trabelsi", "Sfax");
        em.persist(f3);
        em.flush();
        long id3 = f3.getId();

        em.persist(new Appareil("Réfrigérateur", 120, 1, 24, 1, id3));
        em.persist(new Appareil("Ventilateur",    60, 1,  8, 2, id3));
        em.persist(new Appareil("Téléviseur",     80, 1,  5, 3, id3));

        SourceSecours s3 = new SourceSecours();
        s3.setType(TypeSource.AUCUNE);
        s3.setFoyerId(id3);
        em.persist(s3);

        em.persist(new JournalCoupure(LocalDate.of(2026, 11, 21), LocalTime.of(20, 0),
                "El Ain", 150, 1, "Pas de source de secours.", id3));
    }
}
