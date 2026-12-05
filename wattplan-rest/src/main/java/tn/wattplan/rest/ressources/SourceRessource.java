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
import tn.wattplan.commun.TypeSource;
import tn.wattplan.commun.SourceSecours;
import tn.wattplan.rest.dao.FoyerDAO;
import tn.wattplan.rest.dao.SourceSecoursDAO;

/**
 * ============================================================================
 * RESSOURCE REST : la source de secours d'un foyer
 * ============================================================================
 * La ressource est identifiée par le foyer : /sources/{idFoyer}
 *
 *   GET    /sources/{idFoyer}  -> source du foyer (404 si aucune)
 *   POST   /sources            -> créer la source d'un foyer (201)
 *   PUT    /sources/{idFoyer}  -> remplacer/mettre à jour la source du foyer
 *   DELETE /sources/{idFoyer}  -> supprimer la source du foyer
 *
 * Validation : selon le type BATTERIE / GROUPE / AUCUNE, on vérifie les
 * champs utilisés et ON REMET À ZÉRO les champs inutiles pour ne pas
 * enregistrer de valeurs trompeuses.
 */
@Path("/sources")
@Produces(MediaType.APPLICATION_JSON)
public class SourceRessource {

    private final SourceSecoursDAO dao = new SourceSecoursDAO();
    private final FoyerDAO foyerDAO = new FoyerDAO();

    @GET
    @Path("/{idFoyer}")
    public Response parFoyer(@PathParam("idFoyer") Long idFoyer) {
        SourceSecours source = dao.findByFoyer(idFoyer);
        if (source == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + idFoyer + " n'a pas de source de secours enregistrée.");
        }
        return Response.ok(source).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response creer(SourceSecours source) {
        String erreur = valider(source);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        if (foyerDAO.findById(source.getFoyerId()) == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + source.getFoyerId() + " n'existe pas.");
        }
        if (dao.findByFoyer(source.getFoyerId()) != null) {
            return FoyerRessource.erreur(Response.Status.CONFLICT,
                    "Le foyer " + source.getFoyerId()
                            + " possède déjà une source : utilisez PUT /sources/"
                            + source.getFoyerId() + " pour la modifier.");
        }
        source.setId(null);
        dao.save(source);
        return Response.status(Response.Status.CREATED).entity(source).build();
    }

    @PUT
    @Path("/{idFoyer}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response modifier(@PathParam("idFoyer") Long idFoyer, SourceSecours source) {
        String erreur = valider(source);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        SourceSecours existante = dao.findByFoyer(idFoyer);
        if (existante == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + idFoyer + " n'a pas de source de secours.");
        }
        source.setId(existante.getId());   // on met à jour la source existante
        source.setFoyerId(idFoyer);
        dao.update(source);
        return Response.ok(source).build();
    }

    @DELETE
    @Path("/{idFoyer}")
    public Response supprimer(@PathParam("idFoyer") Long idFoyer) {
        SourceSecours existante = dao.findByFoyer(idFoyer);
        if (existante == null) {
            return FoyerRessource.erreur(Response.Status.NOT_FOUND,
                    "Le foyer " + idFoyer + " n'a pas de source de secours.");
        }
        dao.delete(existante.getId());
        return Response.noContent().build();
    }

    /**
     * Valide la source et nettoie les champs qui ne correspondent pas au type.
     * @return null si tout est correct, sinon le message d'erreur.
     */
    private String valider(SourceSecours s) {
        if (s == null) {
            return "La source de secours est vide.";
        }
        if (s.getFoyerId() == null) {
            return "L'identifiant du foyer est obligatoire.";
        }
        if (s.getType() == null) {
            return "Le type de source est obligatoire (BATTERIE, GROUPE ou AUCUNE).";
        }

        if (s.getType() == TypeSource.AUCUNE) {
            // Aucune source : tous les champs techniques sont remis à zéro
            s.setReserveMaxKwh(0);
            s.setReserveActuelle(0);
            s.setRendementPourcent(100);
            s.setPuissanceSourceKw(0);
            s.setCapaciteReservoirLitres(null);
            s.setConsommationLitresHeure(null);
            return null;
        }

        if (s.getType() == TypeSource.BATTERIE) {
            if (s.getReserveMaxKwh() <= 0 || s.getReserveMaxKwh() > 1000) {
                return "La capacité de la batterie doit être comprise entre 0 et 1000 kWh.";
            }
            if (s.getReserveActuelle() < 0 || s.getReserveActuelle() > s.getReserveMaxKwh()) {
                return "La réserve actuelle doit être comprise entre 0 et la capacité maximale.";
            }
            if (s.getRendementPourcent() < 1 || s.getRendementPourcent() > 100) {
                return "Le rendement doit être compris entre 1 et 100 %.";
            }
            if (s.getPuissanceSourceKw() < 0 || s.getPuissanceSourceKw() > 100) {
                return "La puissance du chargeur doit être comprise entre 0 et 100 kW.";
            }
            // Champs du groupe remis à zéro
            s.setCapaciteReservoirLitres(null);
            s.setConsommationLitresHeure(null);
            return null;
        }

        // GROUPE
        if (s.getCapaciteReservoirLitres() == null
                || s.getCapaciteReservoirLitres() <= 0
                || s.getCapaciteReservoirLitres() > 10000) {
            return "La capacité du réservoir doit être comprise entre 0 et 10000 litres.";
        }
        if (s.getReserveActuelle() < 0 || s.getReserveActuelle() > 100) {
            return "Le niveau du réservoir doit être un pourcentage entre 0 et 100.";
        }
        if (s.getConsommationLitresHeure() == null
                || s.getConsommationLitresHeure() <= 0
                || s.getConsommationLitresHeure() > 100) {
            return "La consommation doit être comprise entre 0 et 100 L/h.";
        }
        if (s.getPuissanceSourceKw() <= 0 || s.getPuissanceSourceKw() > 500) {
            return "La puissance du groupe doit être comprise entre 0 et 500 kW.";
        }
        // La réserve maximale en kWh n'a pas de sens pour un groupe
        s.setReserveMaxKwh(0);
        return null;
    }
}
