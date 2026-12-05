package tn.wattplan.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Point d'entrée du service REST.
 *
 * @ApplicationPath("/api") : toutes les ressources JAX-RS sont accessibles
 * sous l'URL de base  http://localhost:8080/wattplan-rest/api
 *
 * Tomcat héberge la servlet Jersey qui lit les annotations @Path et dirige
 * chaque requête HTTP vers la bonne classe (voir le cours REST).
 */
@ApplicationPath("/api")
public class RestApplication extends Application {
    // L'annotation suffit : JAX-RS (Jersey) découvre automatiquement
    // toutes les classes annotées @Path du projet.
}
