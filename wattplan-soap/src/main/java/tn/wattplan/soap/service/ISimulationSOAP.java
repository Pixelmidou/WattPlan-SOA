package tn.wattplan.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.ResultatSimulation;
import tn.wattplan.soap.modele.FoyerXML;
import tn.wattplan.soap.modele.JournalXML;

/**
 * ============================================================================
 * CONTRAT du service web SOAP "ServiceSimulation"
 * ============================================================================
 * Cette interface annotée avec @WebService décrit les opérations exposées.
 * Jakarta XML Web Services génère automatiquement le WSDL et le XSD à partir
 * de ce contrat (consultables sur http://localhost:8686/wattplan?wsdl).
 *
 * Rôle de chaque annotation :
 *   @WebService(name="...")         -> nom du portType dans le WSDL
 *   targetNamespace                 -> espace de noms des messages XML
 *   @WebMethod(operationName="...") -> nom de l'opération dans le WSDL
 *   @WebParam(name="...")           -> nom du paramètre dans le XML SOAP
 *   @WebResult(name="...")          -> nom de l'élément de réponse
 *
 * Répartition des opérations :
 *   - simuler        : calcul d'une simulation complète (moteur métier)
 *   - obtenirXmlFoyer: renvoie un objet métier sérialisé en XML par JAXB
 *   - ajouterCoupure : reçoit un objet JournalXML et le convertit (JAXB)
 *   - validerFoyerXML: vérifie qu'un foyer respecte les bornes du domaine
 *                      (erreurs renvoyées sous forme de SOAP Fault)
 */
@WebService(name = "ServiceSimulation",
        targetNamespace = "http://soap.wattplan.tn/")
public interface ISimulationSOAP {

    /**
     * Simule la réserve d'un foyer sur plusieurs cycles courant/coupure.
     * @return le résultat complet (cycles, réserve finale, statut)
     */
    @WebMethod(operationName = "simuler")
    @WebResult(name = "resultat")
    ResultatSimulation simuler(
            @WebParam(name = "demande") DemandeSimulation demande);

    /**
     * Reçoit un foyer (déjà converti du XML vers Java par JAXB)
     * et renvoie sa description au format XML.
     * C'est la démonstration du "marshalling" JAXB : objet Java -> XML.
     */
    @WebMethod(operationName = "obtenirXmlFoyer")
    @WebResult(name = "xmlFoyer")
    String obtenirXmlFoyer(
            @WebParam(name = "foyer") FoyerXML foyer);

    /**
     * Enregistre une coupure déclarée et renvoie son résumé.
     * (Pas de base de données côté SOAP : le journal persistant est géré par REST.)
     */
    @WebMethod(operationName = "ajouterCoupure")
    @WebResult(name = "resume")
    String ajouterCoupure(
            @WebParam(name = "coupure") JournalXML coupure);

    /**
     * Vérifie les bornes d'un foyer (puissance, quantité, priorité).
     * Si une valeur est incorrecte, le service renvoie une SOAP Fault
     * avec un message en français.
     * @return "Foyer valide" si tout est correct
     */
    @WebMethod(operationName = "validerFoyer")
    @WebResult(name = "message")
    String validerFoyer(
            @WebParam(name = "foyer") FoyerXML foyer);
}
