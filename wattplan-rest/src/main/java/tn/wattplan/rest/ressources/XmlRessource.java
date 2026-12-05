package tn.wattplan.rest.ressources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.w3c.dom.Document;
import tn.wattplan.commun.OutilsXML;
import tn.wattplan.commun.OutilsXPath;

import java.io.InputStream;
import java.util.List;

/**
 * ============================================================================
 * RESSOURCE REST : démonstration XML / XSD / XPath
 * ============================================================================
 *   GET  /xml/etat
 *        -> charge le document foyer-exemple.xml, le valide avec
 *           wattplan.xsd et renvoie le résultat + quelques statistiques XPath.
 *
 *   POST /xml/xpath?requete=//appareil[@priorite='1']/nom
 *        -> exécute la requête XPath sur le document et renvoie les valeurs.
 *
 * Le document et le schéma sont copiés dans le .war (dossier WEB-INF/classes/xml)
 * et lus avec la classe OutilsXML (JAXP).
 */
@Path("/xml")
@Produces(MediaType.APPLICATION_JSON)
public class XmlRessource {

    /** Charge le document XML embarqué dans l'application (.war). */
    private Document chargerDocument() throws Exception {
        // getResourceAsStream lit un fichier du classpath (donc du .war)
        InputStream flux = getClass().getClassLoader()
                .getResourceAsStream("xml/foyer-exemple.xml");
        if (flux == null) {
            throw new IllegalStateException("Fichier xml/foyer-exemple.xml introuvable.");
        }
        return OutilsXML.chargerFlux(flux);
    }

    /** URL du schéma XSD embarqué dans l'application. */
    private java.net.URL urlSchema() {
        return getClass().getClassLoader().getResource("xml/wattplan.xsd");
    }

    @GET
    @Path("/etat")
    public Response etat() {
        try {
            Document document = chargerDocument();
            java.net.URL schema = urlSchema();
            if (schema == null) {
                return Response.serverError()
                        .entity(new ErreurJSON("Schéma xml/wattplan.xsd introuvable."))
                        .build();
            }

            String erreur = OutilsXML.valider(document, schema);

            ReponseEtatXML etat = new ReponseEtatXML();
            etat.fichier = "foyer-exemple.xml";
            etat.schema = "wattplan.xsd";
            etat.validation = (erreur == null) ? "DOCUMENT VALIDE" : "DOCUMENT INVALIDE";
            etat.detailErreur = erreur;
            etat.nombreFoyers = (int) OutilsXPath.executerNombre(document,
                    "count(/wattplan/foyer)");
            etat.nombreAppareils = (int) OutilsXPath.executerNombre(document,
                    "count(//appareil)");
            etat.nombreCoupures = (int) OutilsXPath.executerNombre(document,
                    "count(//coupure)");
            etat.dureeTotaleCoupuresMinutes = (int) OutilsXPath.executerNombre(document,
                    "sum(//coupure/dureeMinutes)");
            return Response.ok(etat).build();
        } catch (Exception e) {
            return Response.serverError()
                    .entity(new ErreurJSON("Erreur XML : " + e.getMessage()))
                    .build();
        }
    }

    @POST
    @Path("/xpath")
    @Consumes(MediaType.TEXT_PLAIN)
    public Response xpath(String requete) {
        if (requete == null || requete.isBlank()) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST,
                    "La requête XPath est vide.");
        }
        try {
            Document document = chargerDocument();
            // On essaie d'abord comme liste de nœuds, puis comme nombre
            ReponseXPath reponse = new ReponseXPath();
            reponse.requete = requete;
            try {
                List<String> valeurs = OutilsXPath.executer(document, requete);
                reponse.type = "nodes";
                reponse.valeurs = valeurs.toArray(new String[0]);
                reponse.nombre = valeurs.size();
            } catch (Exception e) {
                // count(), sum()... ne renvoient pas de liste de nœuds
                double nombre = OutilsXPath.executerNombre(document, requete);
                reponse.type = "nombre";
                reponse.valeurNombre = nombre;
                reponse.nombre = 1;
            }
            return Response.ok(reponse).build();
        } catch (Exception e) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST,
                    "Requête XPath invalide : " + e.getMessage());
        }
    }

    /** Corps JSON de la réponse GET /xml/etat. */
    public static class ReponseEtatXML {
        public String fichier;
        public String schema;
        public String validation;
        public String detailErreur;
        public int nombreFoyers;
        public int nombreAppareils;
        public int nombreCoupures;
        public int dureeTotaleCoupuresMinutes;
    }

    /** Corps JSON de la réponse POST /xml/xpath. */
    public static class ReponseXPath {
        public String requete;
        public String type;
        public String[] valeurs = new String[0];
        public double valeurNombre;
        public int nombre;
    }
}
