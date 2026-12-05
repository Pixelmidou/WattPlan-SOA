package tn.wattplan.client.soap.generated;

import tn.wattplan.client.generated.AppareilSimule;
import tn.wattplan.client.generated.DemandeSimulation;
import tn.wattplan.client.generated.TypeSource;
import tn.wattplan.client.generated.ResultatSimulation;
import tn.wattplan.client.generated.ServiceSimulation;
import tn.wattplan.client.generated.SimulationSOAPService;

import java.util.List;

/**
 * ============================================================================
 * CLIENT DU SERVICE WEB SOAP (proxy généré à partir du WSDL)
 * ============================================================================
 * La classe SimulationSOAPService a été GÉNÉRÉE AUTOMATIQUEMENT par wsimport
 * à partir de http://localhost:8686/wattplan?wsdl.
 * Elle contient un "proxy" (stub) qui traduit un appel Java en message SOAP :
 *
 *   SimulationSOAPService service = new SimulationSOAPService();
 *   ServiceSimulation port = service.getServiceSimulationPort();
 *   ResultatSimulation resultat = port.simuler(demande);
 *
 * Le développeur appelle une méthode Java ; la requête SOAP, l'envoi HTTP,
 * la réponse XML et la désérialisation JAXB sont transparents.
 *
 * Prérequis :
 *   1. les classes tn.wattplan.client.generated.* doivent avoir été générées :
 *      c'est automatique pendant la compilation Maven (étape generate-sources),
 *      à partir du WSDL livré dans docs/wsdl/ — aucun serveur n'est nécessaire ;
 *   2. le serveur SOAP doit être lancé pour que les appels aboutissent.
 */
public class ClientSOAP {

    private final ServiceSimulation port;

    public ClientSOAP() {
        // 1. Création du "service" à partir des classes générées
        SimulationSOAPService service = new SimulationSOAPService();

        // 2. Récupération du proxy (port) : c'est lui qui parle SOAP
        this.port = service.getServiceSimulationPort();
    }

    /** Version simplifiée : envoie une demande et renvoie le résultat en texte. */
    public String simuler(String nomFoyer, double heuresCourant, double heuresCoupure,
                          int nombreCycles, String typeSource,
                          double reserve, double capacite, double puissanceKw,
                          List<String[]> appareils) {

        // ---- Construction de l'objet de demande (classes générées) ----
        DemandeSimulation demande = new DemandeSimulation();
        demande.setNomFoyer(nomFoyer);
        demande.setHeuresCourant(heuresCourant);
        demande.setHeuresCoupure(heuresCoupure);
        demande.setNombreCycles(nombreCycles);
        demande.setTypeSource(TypeSource.fromValue(typeSource));
        demande.setReserveDepart(reserve);
        demande.setCapaciteMax(capacite);
        demande.setPuissanceSourceKw(puissanceKw);
        demande.setRendementPourcent(100);
        demande.setConsommationLitresHeure(0);

        for (String[] a : appareils) {
            // a = { nom, puissanceW, quantite, priorite }
            AppareilSimule appareil = new AppareilSimule();
            appareil.setNom(a[0]);
            appareil.setPuissanceW(Double.parseDouble(a[1]));
            appareil.setQuantite(Integer.parseInt(a[2]));
            appareil.setPriorite(Integer.parseInt(a[3]));
            demande.getAppareils().add(appareil);
        }

        // ---- Appel de l'opération distante (proxy -> skeleton) ----
        ResultatSimulation resultat = port.simuler(demande);

        // ---- Mise en forme du résultat pour l'affichage ----
        StringBuilder texte = new StringBuilder();
        texte.append("--- Résultat reçu du service SOAP (proxy généré par wsimport) ---\n");
        texte.append("Statut        : ").append(resultat.getStatut()).append("\n");
        texte.append("Message       : ").append(resultat.getMessage()).append("\n");
        texte.append("Puissance P1  : ").append(resultat.getPuissanceP1P2Kw())
                .append(" kW (P1+P2)\n");
        texte.append("Énergie/coup. : ").append(resultat.getEnergieP1ParCoupureKwh())
                .append(" kWh\n");
        texte.append("Réserve finale: ").append(resultat.getReserveFinale()).append("\n");
        texte.append("Cycles simulés: ").append(resultat.getCyclesSimules()).append("\n\n");

        for (tn.wattplan.client.generated.CycleResultat cycle : resultat.getCycles()) {
            texte.append("Cycle ").append(cycle.getNumero())
                    .append(" : ").append(cycle.getCommentaire()).append("\n");
        }
        return texte.toString();
    }
}
