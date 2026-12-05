package tn.wattplan.soap.service;

import jakarta.jws.WebService;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import tn.wattplan.commun.AppareilSimule;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.TypeSource;
import tn.wattplan.commun.ResultatSimulation;
import tn.wattplan.commun.SimulationMoteur;
import tn.wattplan.soap.modele.AppareilXML;
import tn.wattplan.soap.modele.FoyerXML;
import tn.wattplan.soap.modele.JournalXML;

import java.io.StringWriter;

/**
 * ============================================================================
 * IMPLÉMENTATION du service web SOAP
 * ============================================================================
 * Cette classe NE CALCULE RIEN elle-même : elle délègue au moteur métier
 * (SimulationMoteur, dans le module commun), exactement comme la classe
 * CalculWS du cours délègue à la classe Calculatrice.
 *
 * Separation des couches :
 *   couche service (ici)   -> communication SOAP, conversion XML
 *   couche métier          -> SimulationMoteur (règles de calcul)
 *   couche modèle          -> DemandeSimulation, ResultatSimulation, FoyerXML...
 *
 * @WebService(endpointInterface=...) : l'implémentation est reliée au contrat
 * ISimulationSOAP (le WSDL sera généré à partir de l'interface).
 */
@WebService(endpointInterface = "tn.wattplan.soap.service.ISimulationSOAP",
        name = "ServiceSimulation",
        targetNamespace = "http://soap.wattplan.tn/")
public class SimulationSOAP implements ISimulationSOAP {

    // Le moteur métier partagé avec le service REST
    private final SimulationMoteur moteur = new SimulationMoteur();

    @Override
    public ResultatSimulation simuler(DemandeSimulation demande) {
        // 1. Vérification des paramètres (sinon SOAP Fault, voir ServeurSOAP)
        String erreur = SimulationMoteur.verifier(demande);
        if (erreur != null) {
            throw new IllegalArgumentException(erreur);
        }

        // 2. Calcul délégué au moteur métier
        ResultatSimulation resultat = moteur.simuler(demande);

        // 3. Résultat renvoyé : JAXB le convertit automatiquement en XML SOAP
        return resultat;
    }

    @Override
    public String obtenirXmlFoyer(FoyerXML foyer) {
        if (foyer == null) {
            throw new IllegalArgumentException("Le foyer fourni est vide.");
        }
        try {
            // JAXBContext : point de départ de JAXB (comme documenté dans le cours)
            JAXBContext contexte = JAXBContext.newInstance(FoyerXML.class);
            Marshaller marshaller = contexte.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);

            StringWriter texte = new StringWriter();
            marshaller.marshal(foyer, texte); // objet Java -> XML
            return texte.toString();
        } catch (Exception e) {
            throw new RuntimeException("Impossible de convertir le foyer en XML : "
                    + e.getMessage());
        }
    }

    @Override
    public String ajouterCoupure(JournalXML coupure) {
        if (coupure == null) {
            throw new IllegalArgumentException("La coupure fournie est vide.");
        }
        if (coupure.getDureeMinutes() <= 0) {
            throw new IllegalArgumentException("La durée de la coupure doit être positive.");
        }
        // Le service SOAP confirme la réception du message JAXB.
        // Le stockage permanent se fait via le service REST (module wattplan-rest).
        return "Coupure reçue du foyer " + coupure.getFoyerId()
                + " : " + coupure.getQuartier()
                + " le " + coupure.getDateCoupure()
                + " à " + coupure.getHeureDebut()
                + " (" + coupure.getDureeMinutes() + " minutes, "
                + coupure.getReprisesDansJournee() + " reprise(s)). "
                + "Utilisez le service REST /journal pour l'enregistrer en base.";
    }

    @Override
    public String validerFoyer(FoyerXML foyer) {
        if (foyer == null || foyer.getNom() == null || foyer.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du foyer est obligatoire.");
        }
        if (foyer.getAppareils() == null || foyer.getAppareils().isEmpty()) {
            throw new IllegalArgumentException("Le foyer doit contenir au moins un appareil.");
        }

        // On construit une demande de simulation pour réutiliser la même
        // vérification des bornes que le calcul (puissance, quantité, priorité).
        DemandeSimulation demande = new DemandeSimulation();
        demande.setTypeSource(TypeSource.AUCUNE);
        demande.setHeuresCoupure(1);

        AppareilSimule[] appareils = new AppareilSimule[foyer.getAppareils().size()];
        for (int i = 0; i < foyer.getAppareils().size(); i++) {
            AppareilXML a = foyer.getAppareils().get(i);
            // Le nom de l'appareil ne peut pas être vide
            if (a.getNom() == null || a.getNom().isBlank()) {
                throw new IllegalArgumentException(
                        "Chaque appareil doit avoir un nom (appareil n°" + (i + 1) + ").");
            }
            AppareilSimule simule = new AppareilSimule(a.getNom(), a.getPuissanceW(),
                    a.getQuantite(), a.getPriorite());
            appareils[i] = simule;
        }
        demande.setAppareils(appareils);

        String erreur = SimulationMoteur.verifier(demande);
        if (erreur != null) {
            // Erreur métier -> le serveur la transforme en SOAP Fault
            throw new IllegalArgumentException(erreur);
        }
        return "Foyer valide : " + foyer.getAppareils().size() + " appareil(s).";
    }
}
