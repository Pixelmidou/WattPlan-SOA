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
import tn.wattplan.commun.JournalCoupure;
import tn.wattplan.rest.dao.FoyerDAO;
import tn.wattplan.rest.dao.JournalDAO;

import java.util.List;

/**
 * ============================================================================
 * RESSOURCE REST : le journal des coupures déclarées
 * ============================================================================
 *   GET    /journal               -> toutes les coupures
 *   GET    /journal?foyerId=1     -> coupures d'un foyer
 *   GET    /journal/{id}          -> une coupure
 *   POST   /journal               -> déclarer une coupure               (201)
 *   PUT    /journal/{id}          -> modifier une coupure
 *   DELETE /journal/{id}          -> supprimer une coupure              (204)
 *
 * Validation : date et heure obligatoires, durée entre 1 et 1440 minutes,
 * reprises entre 0 et 10, quartier obligatoire, foyer existant.
 */
@Path("/journal")
@Produces(MediaType.APPLICATION_JSON)
public class JournalRessource {

    private final JournalDAO dao = new JournalDAO();
    private final FoyerDAO foyerDAO = new FoyerDAO();

    @GET
    public Response liste(@QueryParam("foyerId") Long foyerId) {
        List<JournalCoupure> coupures;
        if (foyerId == null) {
            coupures = dao.findAll();
        } else {
            coupures = dao.findByFoyer(foyerId);
        }
        return Response.ok(coupures).build();
    }

    @GET
    @Path("/{id}")
    public Response parId(@PathParam("id") Long id) {
        JournalCoupure coupure = dao.findById(id);
        if (coupure == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "La coupure " + id + " n'existe pas.");
        }
        return Response.ok(coupure).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(JournalCoupure coupure) {
        String erreur = valider(coupure);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        if (foyerDAO.findById(coupure.getFoyerId()) == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + coupure.getFoyerId() + " n'existe pas.");
        }
        coupure.setId(null);
        dao.save(coupure);
        return Response.status(Response.Status.CREATED)
                .entity(coupure)
                .header("Location", "/wattplan-rest/api/journal/" + coupure.getId())
                .build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifier(@PathParam("id") Long id, JournalCoupure coupure) {
        String erreur = valider(coupure);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        coupure.setId(id);
        if (!dao.update(coupure)) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "La coupure " + id + " n'existe pas.");
        }
        return Response.ok(coupure).build();
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        if (!dao.delete(id)) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "La coupure " + id + " n'existe pas.");
        }
        return Response.noContent().build();
    }

    private String valider(JournalCoupure c) {
        if (c == null) {
            return "La coupure est vide.";
        }
        if (c.getDateCoupure() == null) {
            return "La date de la coupure est obligatoire (format AAAA-MM-JJ).";
        }
        if (c.getHeureDebut() == null) {
            return "L'heure de début est obligatoire (format HH:MM).";
        }
        if (c.getQuartier() == null || c.getQuartier().isBlank()) {
            return "Le quartier est obligatoire.";
        }
        if (c.getDureeMinutes() < 1 || c.getDureeMinutes() > 1440) {
            return "La durée doit être comprise entre 1 et 1440 minutes.";
        }
        if (c.getReprisesDansJournee() < 0 || c.getReprisesDansJournee() > 10) {
            return "Le nombre de reprises doit être compris entre 0 et 10.";
        }
        if (c.getFoyerId() == null) {
            return "L'identifiant du foyer est obligatoire.";
        }
        return null;
    }
}
