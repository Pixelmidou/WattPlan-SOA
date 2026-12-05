package tn.wattplan.client.rest;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.wattplan.commun.Appareil;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.Foyer;
import tn.wattplan.commun.JournalCoupure;
import tn.wattplan.commun.ResultatSimulation;
import tn.wattplan.commun.SourceSecours;

import java.io.StringReader;
import java.util.Arrays;
import java.util.List;

/**
 * ============================================================================
 * CLIENT REST de l'interface graphique
 * ============================================================================
 * Chaque méthode appelle un endpoint du service REST déployé sur Tomcat :
 *   http://localhost:8080/wattplan-rest/api/...
 *
 * La bibliothèque "Jersey Client" transforme automatiquement :
 *   - un objet Java envoyé  -> JSON (Content-Type: application/json)
 *   - la réponse JSON       -> objet Java
 *
 * En cas d'erreur HTTP (400, 404, 409...), on lit le message JSON
 * { "erreur": "..." } et on lève une RuntimeException avec ce message :
 * l'interface graphique peut ainsi afficher une erreur claire.
 */
public class ClientREST {

    public static final String BASE = "http://localhost:8080/wattplan-rest/api";

    private final Client client = ClientBuilder.newClient();

    // =====================================================================
    // FOYERS
    // =====================================================================

    public List<Foyer> listerFoyers() {
        try (Response r = client.target(BASE + "/foyers").request(MediaType.APPLICATION_JSON).get()) {
            verifier(r);
            Foyer[] tableau = r.readEntity(Foyer[].class);
            return Arrays.asList(tableau);
        }
    }

    public Foyer creerFoyer(Foyer foyer) {
        try (Response r = client.target(BASE + "/foyers")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(foyer, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(Foyer.class);
        }
    }

    public Foyer modifierFoyer(long id, Foyer foyer) {
        try (Response r = client.target(BASE + "/foyers/" + id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(foyer, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(Foyer.class);
        }
    }

    public void supprimerFoyer(long id) {
        try (Response r = client.target(BASE + "/foyers/" + id)
                .request(MediaType.APPLICATION_JSON).delete()) {
            verifier(r);
        }
    }

    // =====================================================================
    // APPAREILS
    // =====================================================================

    public List<Appareil> listerAppareils(long foyerId) {
        try (Response r = client.target(BASE + "/appareils?foyerId=" + foyerId)
                .request(MediaType.APPLICATION_JSON).get()) {
            verifier(r);
            Appareil[] tableau = r.readEntity(Appareil[].class);
            return Arrays.asList(tableau);
        }
    }

    public Appareil creerAppareil(Appareil appareil) {
        try (Response r = client.target(BASE + "/appareils")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(appareil, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(Appareil.class);
        }
    }

    public void modifierAppareil(long id, Appareil appareil) {
        try (Response r = client.target(BASE + "/appareils/" + id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(appareil, MediaType.APPLICATION_JSON))) {
            verifier(r);
        }
    }

    public void supprimerAppareil(long id) {
        try (Response r = client.target(BASE + "/appareils/" + id)
                .request(MediaType.APPLICATION_JSON).delete()) {
            verifier(r);
        }
    }

    // =====================================================================
    // SOURCE DE SECOURS
    // =====================================================================

    /** Renvoie la source du foyer, ou null si elle n'existe pas (404). */
    public SourceSecours obtenirSource(long foyerId) {
        try (Response r = client.target(BASE + "/sources/" + foyerId)
                .request(MediaType.APPLICATION_JSON).get()) {
            if (r.getStatus() == 404) {
                return null;
            }
            verifier(r);
            return r.readEntity(SourceSecours.class);
        }
    }

    public SourceSecours creerSource(SourceSecours source) {
        try (Response r = client.target(BASE + "/sources")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(source, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(SourceSecours.class);
        }
    }

    public SourceSecours modifierSource(long foyerId, SourceSecours source) {
        try (Response r = client.target(BASE + "/sources/" + foyerId)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(source, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(SourceSecours.class);
        }
    }

    // =====================================================================
    // JOURNAL DES COUPURES
    // =====================================================================

    public List<JournalCoupure> listerJournal(Long foyerId) {
        String url = (foyerId == null) ? BASE + "/journal" : BASE + "/journal?foyerId=" + foyerId;
        try (Response r = client.target(url).request(MediaType.APPLICATION_JSON).get()) {
            verifier(r);
            JournalCoupure[] tableau = r.readEntity(JournalCoupure[].class);
            return Arrays.asList(tableau);
        }
    }

    public JournalCoupure creerCoupure(JournalCoupure coupure) {
        try (Response r = client.target(BASE + "/journal")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(coupure, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(JournalCoupure.class);
        }
    }

    public void modifierCoupure(long id, JournalCoupure coupure) {
        try (Response r = client.target(BASE + "/journal/" + id)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(coupure, MediaType.APPLICATION_JSON))) {
            verifier(r);
        }
    }

    public void supprimerCoupure(long id) {
        try (Response r = client.target(BASE + "/journal/" + id)
                .request(MediaType.APPLICATION_JSON).delete()) {
            verifier(r);
        }
    }

    // =====================================================================
    // SIMULATION
    // =====================================================================

    public ResultatSimulation simuler(DemandeSimulation demande) {
        try (Response r = client.target(BASE + "/simulation")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(demande, MediaType.APPLICATION_JSON))) {
            verifier(r);
            return r.readEntity(ResultatSimulation.class);
        }
    }

    // =====================================================================
    // XML / XSD / XPATH
    // =====================================================================

    /** Renvoie le JSON brut de l'état XML (validation + statistiques). */
    public String etatXml() {
        try (Response r = client.target(BASE + "/xml/etat")
                .request(MediaType.APPLICATION_JSON).get()) {
            verifier(r);
            return r.readEntity(String.class);
        }
    }

    /** Exécute une requête XPath et renvoie le JSON brut du résultat. */
    public String executerXPath(String requete) {
        try (Response r = client.target(BASE + "/xml/xpath")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(requete, MediaType.TEXT_PLAIN))) {
            verifier(r);
            return r.readEntity(String.class);
        }
    }

    // =====================================================================
    // GESTION DES ERREURS
    // =====================================================================

    /**
     * Si le code HTTP n'est pas 2xx, on lit le corps JSON
     * { "erreur": "message" } et on lève une RuntimeException.
     */
    private void verifier(Response r) {
        int code = r.getStatus();
        if (code >= 200 && code < 300) {
            return;
        }
        String corps = r.readEntity(String.class);
        String message = "Erreur HTTP " + code;
        try {
            JsonObject objet = Json.createReader(new StringReader(corps)).readObject();
            if (objet.containsKey("erreur")) {
                message = objet.getString("erreur");
            }
        } catch (Exception ignore) {
            // corps non JSON : on garde le message générique
        }
        throw new RuntimeException(message);
    }
}
