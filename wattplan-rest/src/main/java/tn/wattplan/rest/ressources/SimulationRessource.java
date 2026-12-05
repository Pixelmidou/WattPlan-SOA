package tn.wattplan.rest.ressources;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.ResultatSimulation;
import tn.wattplan.commun.SimulationMoteur;

/**
 * ============================================================================
 * RESSOURCE REST : lancer une simulation
 * ============================================================================
 *   POST /simulation        -> calcule et renvoie le résultat (non stocké)
 *   POST /simulation/foyers -> compare plusieurs foyers en une seule fois
 *
 * Le corps de la requête est le JSON d'une DemandeSimulation, par exemple :
 * {
 *   "nomFoyer": "Famille Khabou",
 *   "heuresCourant": 1, "heuresCoupure": 2, "nombreCycles": 3,
 *   "typeSource": "BATTERIE",
 *   "reserveDepart": 4.2, "capaciteMax": 5.0,
 *   "puissanceSourceKw": 1.2, "rendementPourcent": 92,
 *   "appareils": [
 *     { "nom": "Réfrigérateur", "puissanceW": 150, "quantite": 1, "priorite": 1 }
 *   ]
 * }
 *
 * Codes renvoyés :
 *   200 : simulation calculée (le champ "statut" peut valoir INCOMPLET :
 *         cela reste un résultat normal, simplement non couvert entièrement)
 *   400 : paramètres invalides -> { "erreur": "..." }
 */
@Path("/simulation")
@Produces(MediaType.APPLICATION_JSON)
public class SimulationRessource {

    private final SimulationMoteur moteur = new SimulationMoteur();

    /** Demande simple : un foyer, une source, des appareils. */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response simuler(DemandeSimulation demande) {
        String erreur = SimulationMoteur.verifier(demande);
        if (erreur != null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, erreur);
        }
        ResultatSimulation resultat = moteur.simuler(demande);
        return Response.ok(resultat).build();
    }

    /**
     * Comparaison de foyers.
     * Corps attendu : { "noms": ["Foyer A", "Foyer B"],
     *                   "appareilsParFoyer": [[...], [...]],
     *                   "scenario": { ...DemandeSimulation sans appareils... } }
     * On utilise des tableaux simples pour rester proche des notions du cours
     * (pas de Map générique complexe).
     */
    public static class DemandeComparaison {
        public String[] noms;
        public tn.wattplan.commun.AppareilSimule[][] appareilsParFoyer;
        public DemandeSimulation scenario;
    }

    @POST
    @Path("/foyers")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response comparer(DemandeComparaison demande) {
        if (demande == null || demande.scenario == null) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST,
                    "Le scénario (durées, source) est obligatoire.");
        }
        try {
            ResultatSimulation resultat = moteur.simulerFoyers(
                    demande.noms, demande.appareilsParFoyer, demande.scenario);
            return Response.ok(resultat).build();
        } catch (IllegalArgumentException e) {
            return FoyerRessource.erreur(Response.Status.BAD_REQUEST, e.getMessage());
        }
    }
}
