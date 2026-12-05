package tn.wattplan.soap.serveur;

import jakarta.xml.ws.Endpoint;
import tn.wattplan.soap.service.SimulationSOAP;

/**
 * ============================================================================
 * PUBLICATION DU SERVICE WEB SOAP (cycle de vie du service)
 * ============================================================================
 * La méthode Endpoint.publish(...) publie le service de façon autonome,
 * sans serveur d'application (comme dans le TP2).
 *
 * Après le lancement :
 *   - WSDL : http://localhost:8686/wattplan?wsdl
 *   - XSD généré : http://localhost:8686/wattplan?xsd=1
 *   - test possible avec SoapUI en important l'URL du WSDL
 *
 * Lancement recommandé (le jar contient toutes les dépendances) :
 * <pre>java -jar wattplan-soap/target/wattplan-soap.jar</pre>
 *
 * Le lancement par « mvn exec:java » fonctionne pour les appels normaux, mais
 * casse la sérialisation des SOAP Fault : la bibliothèque JAXB n'est alors pas
 * visible depuis le classpath de l'application. Le jar, lui, la contient.
 *
 * Pour arrêter le service : Ctrl+C dans le terminal.
 */
public class ServeurSOAP {

    // Adresse de publication (port 8686 comme dans les TP du cours)
    public static final String ADRESSE = "http://localhost:8686/wattplan";

    public static void main(String[] args) {
        System.out.println("Démarrage du service web SOAP WattPlan...");

        SimulationSOAP service = new SimulationSOAP();

        // Publication du service : génère le WSDL automatiquement
        Endpoint endpoint = Endpoint.publish(ADRESSE, service);

        System.out.println("Service SOAP publié   : " + ADRESSE);
        System.out.println("Contrat WSDL          : " + ADRESSE + "?wsdl");
        System.out.println("Schéma XSD généré     : " + ADRESSE + "?xsd=1");
        System.out.println("Etat : " + (endpoint.isPublished() ? "publié" : "non publié"));
        System.out.println("Arrêt : Ctrl+C");
    }
}
