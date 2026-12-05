package tn.wattplan.rest.ressources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.wattplan.commun.Foyer;
import tn.wattplan.rest.dao.FoyerDAO;

import java.util.List;

/**
 * ============================================================================
 * RESSOURCE REST : les foyers
 * ============================================================================
 * URI de base : /wattplan-rest/api/foyers
 *
 *   GET    /foyers        -> liste des foyers                        (200)
 *   GET    /foyers/{id}   -> un foyer                               (200 / 404)
 *   POST   /foyers        -> créer un foyer                         (201 / 400)
 *   PUT    /foyers/{id}   -> modifier un foyer                      (200 / 400 / 404)
 *   DELETE /foyers/{id}   -> supprimer un foyer                     (204 / 404 / 409)
 *
 * Règles de cohérence appliquées ici :
 *   - le nom du foyer est obligatoire (400 si vide) ;
 *   - un foyer inexistant renvoie 404 avec un message JSON ;
 *   - un foyer qui possède encore des appareils ou des coupures
 *     ne peut pas être supprimé (409 Conflict).
 */
@Path("/foyers")
@Produces(MediaType.APPLICATION_JSON)
public class FoyerRessource {

    private final FoyerDAO dao = new FoyerDAO();

    @GET
    public Response liste() {
        List<Foyer> foyers = dao.findAll();
        return Response.ok(foyers).build();
    }

    @GET
    @Path("/{id}")
    public Response parId(@PathParam("id") Long id) {
        Foyer foyer = dao.findById(id);
        if (foyer == null) {
            return erreur(Response.Status.NOT_FOUND, "Le foyer " + id + " n'existe pas.");
        }
        return Response.ok(foyer).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(Foyer foyer) {
        if (foyer == null || foyer.getNom() == null || foyer.getNom().isBlank()) {
            return erreur(Response.Status.BAD_REQUEST, "Le nom du foyer est obligatoire.");
        }
        foyer.setId(null); // l'identifiant est donné par la base
        dao.save(foyer);
        // 201 Created + en-tête Location vers la nouvelle ressource
        return Response.status(Response.Status.CREATED)
                .entity(foyer)
                .header("Location", "/wattplan-rest/api/foyers/" + foyer.getId())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifier(@PathParam("id") Long id, Foyer foyer) {
        if (foyer == null || foyer.getNom() == null || foyer.getNom().isBlank()) {
            return erreur(Response.Status.BAD_REQUEST, "Le nom du foyer est obligatoire.");
        }
        foyer.setId(id); // l'identifiant de l'URI est prioritaire
        if (!dao.update(foyer)) {
            return erreur(Response.Status.NOT_FOUND, "Le foyer " + id + " n'existe pas.");
        }
        return Response.ok(foyer).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        Foyer foyer = dao.findById(id);
        if (foyer == null) {
            return erreur(Response.Status.NOT_FOUND, "Le foyer " + id + " n'existe pas.");
        }
        // Cohérence : on refuse la suppression s'il reste des données liées
        long appareils = dao.nombreAppareils(id);
        long coupures = dao.nombreCoupures(id);
        if (appareils > 0 || coupures > 0) {
            return erreur(Response.Status.CONFLICT,
                    "Le foyer " + id + " possède encore " + appareils + " appareil(s) et "
                            + coupures + " coupure(s) : supprimez-les d'abord.");
        }
        dao.delete(id);
        return Response.noContent().build(); // 204 No Content
    }

    /** Fabrique une réponse d'erreur JSON avec le code HTTP demandé. */
    static Response erreur(Response.Status code, String message) {
        return Response.status(code)
                .entity(new ErreurJSON(message))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
