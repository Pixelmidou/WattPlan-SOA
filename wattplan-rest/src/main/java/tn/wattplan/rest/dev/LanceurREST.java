package tn.wattplan.rest.dev;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.servlet.ServletContainer;

import java.io.File;

/**
 * Démarre le service REST <b>depuis IntelliJ</b>, sans installer Apache Tomcat.
 *
 * <p>Tomcat est une bibliothèque comme une autre : ce programme en crée une instance
 * en mémoire (port 8080), y installe la servlet Jersey, puis attend les requêtes.
 * Le résultat est identique à un déploiement du fichier {@code wattplan-rest.war},
 * mais il n'y a rien à télécharger ni à configurer.</p>
 *
 * <p>Usage dans IntelliJ : clic droit sur cette classe → <b>Run 'LanceurREST.main()'</b>.
 * Adresse de test : <a href="http://localhost:8080/wattplan-rest/api/foyers">
 * http://localhost:8080/wattplan-rest/api/foyers</a></p>
 *
 * <p>Ce lanceur ne sert qu'au développement : le livrable reste le {@code .war},
 * déployé sur un Tomcat 10.1 classique.</p>
 */
public final class LanceurREST {

    /** Port HTTP, le même que celui attendu par le client Swing. */
    private static final int PORT = 8080;

    /** Contexte de l'application : reproduit le dossier webapps/wattplan-rest. */
    private static final String CONTEXTE = "/wattplan-rest";

    private LanceurREST() {
        // classe utilitaire : on ne l'instancie pas
    }

    public static void main(String[] args) throws Exception {

        // 1. Répertoire de travail de Tomcat (fichiers temporaires, logs internes).
        File dossierTravail = new File("target/tomcat-embarque");
        if (!dossierTravail.exists() && !dossierTravail.mkdirs()) {
            System.err.println("Impossible de créer " + dossierTravail.getAbsolutePath());
            return;
        }

        // 2. Création du serveur et du connecteur HTTP sur le port 8080.
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(dossierTravail.getAbsolutePath());
        tomcat.setPort(PORT);
        tomcat.getConnector();               // sans cet appel, le port n'est pas ouvert

        // 3. Une application web minimale : pas de web.xml, une seule servlet.
        //    Jersey parcourt le paquet tn.wattplan.rest, trouve les classes @Path
        //    et dirige chaque URL vers la bonne ressource.
        ResourceConfig configuration = new ResourceConfig();
        configuration.packages("tn.wattplan.rest");

        Context contexte = tomcat.addContext(CONTEXTE, dossierTravail.getAbsolutePath());
        Tomcat.addServlet(contexte, "jersey", new ServletContainer(configuration));
        contexte.addServletMappingDecoded("/api/*", "jersey");

        // 4. Démarrage. Si le port est occupé, Tomcat lève une exception explicite.
        try {
            tomcat.start();
        } catch (LifecycleException e) {
            System.err.println("Démarrage impossible : " + e.getMessage());
            System.err.println("Le port " + PORT + " est probablement déjà utilisé"
                    + " (ancien Tomcat ou ancienne exécution).");
            return;
        }

        System.out.println();
        System.out.println("Service REST démarré (Tomcat embarqué)");
        System.out.println("  foyers   : http://localhost:" + PORT + CONTEXTE + "/api/foyers");
        System.out.println("  état XML : http://localhost:" + PORT + CONTEXTE + "/api/xml/etat");
        System.out.println("Arrêt : bouton Stop (carré rouge) dans IntelliJ.");
        System.out.println();

        // 5. Bloque le programme : le serveur tourne tant qu'on ne l'arrête pas.
        tomcat.getServer().await();
    }
}
