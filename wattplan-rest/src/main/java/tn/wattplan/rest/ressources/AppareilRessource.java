package tn.wattplan.rest.ressources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.wattplan.commun.Appareil;
import tn.wattplan.rest.dao.AppareilDAO;
import tn.wattplan.rest.dao.FoyerDAO;

import java.util.List;

/**
 * ============================================================================
 * RESSOURCE REST : les appareils
 * ============================================================================
 *   GET    /appareils              -> tous les appareils
 *   GET    /appareils?foyerId=1    -> appareils d'un foyer (filtre)
 *   GET    /appareils/{id}         -> un appareil
 *   POST   /appareils              -> créer un appareil               (201)
 *   PUT    /appareils/{id}         -> modifier un appareil
 *   DELETE /appareils/{id}         -> supprimer un appareil           (204)
 *
 * Validation des entrées (400 Bad Request) :
 *   nom obligatoire, puissanceW > 0, quantite entre 1 et 50,
 *   heuresParJour entre 0 et 24, priorite entre 1 et 3,
 *   et le foyer indiqué doit exister (404 sinon).
 */
@Path("/appareils")
@Produces(MediaType.APPLICATION_JSON)
public class AppareilRessource {

    private final AppareilDAO dao = new AppareilDAO();
    private final FoyerDAO foyerDAO = new FoyerDAO();

    @GET
    public Response liste(@QueryParam("foyerId") Long foyerId) {
        List<Appareil> appareils;
        if (foyerId == null) {
            appareils = dao.findAll();
        } else {
            appareils = dao.findByFoyer(foyerId);
        }
        return Response.ok(appareils).build();
    }

    @GET
    @Path("/{id}")
    public Response parId(@PathParam("id") Long id) {
        Appareil appareil = dao.findById(id);
        if (appareil == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "L'appareil " + id + " n'existe pas.");
        }
        return Response.ok(appareil).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(Appareil appareil) {
        String erreur = valider(appareil);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        if (foyerDAO.findById(appareil.getFoyerId()) == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + appareil.getFoyerId() + " n'existe pas.");
        }
        appareil.setId(null);
        dao.save(appareil);
        return Response.status(Response.Status.CREATED)
                .entity(appareil)
                .header("Location", "/wattplan-rest/api/appareils/" + appareil.getId())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifier(@PathParam("id") Long id, Appareil appareil) {
        String erreur = valider(appareil);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        appareil.setId(id);
        if (!dao.update(appareil)) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "L'appareil " + id + " n'existe pas.");
        }
        return Response.ok(appareil).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        if (!dao.delete(id)) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "L'appareil " + id + " n'existe pas.");
        }
        return Response.noContent().build();
    }

    /** Vérifie les bornes du domaine (mêmes règles que le moteur de calcul). */
    private String valider(Appareil a) {
        if (a == null) {
            return "L'appareil est vide.";
        }
        if (a.getNom() == null || a.getNom().isBlank()) {
            return "Le nom de l'appareil est obligatoire.";
        }
        if (a.getPuissanceW() <= 0 || a.getPuissanceW() > 20000) {
            return "La puissance doit être comprise entre 1 et 20000 W.";
        }
        if (a.getQuantite() < 1 || a.getQuantite() > 50) {
            return "La quantité doit être comprise entre 1 et 50.";
        }
        if (a.getHeuresParJour() < 0 || a.getHeuresParJour() > 24) {
            return "Les heures par jour doivent être comprises entre 0 et 24.";
        }
        if (a.getPriorite() < 1 || a.getPriorite() > 3) {
            return "La priorité doit être 1 (indispensable), 2 (important) ou 3 (confort).";
        }
        if (a.getFoyerId() == null) {
            return "L'identifiant du foyer est obligatoire.";
        }
        return null;
    }
}
