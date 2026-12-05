package tn.wattplan.rest.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Accès à l'unité de persistance "WattPlanPU" définie dans
 * src/main/resources/META-INF/persistence.xml.
 *
 * <p>La base est un simple fichier SQLite ({@code wattplan.db}) : aucun serveur
 * n'est à installer, aucun mot de passe n'est à saisir. Hibernate crée le
 * fichier et les tables au premier lancement.</p>
 *
 * <p>Un seul EntityManagerFactory pour toute l'application : il est coûteux
 * à créer, mais on peut ensuite ouvrir autant d'EntityManager que nécessaire.</p>
 */
public final class Persistance {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("WattPlanPU");

    static {
        // Premier lancement : la base est vide, on insère le jeu de démonstration.
        DonneesDemo.initialiserSiBaseVide();
    }

    private Persistance() {
    }

    /** Ouvre une connexion de travail vers la base. */
    public static EntityManager ouvrir() {
        return EMF.createEntityManager();
    }
}
