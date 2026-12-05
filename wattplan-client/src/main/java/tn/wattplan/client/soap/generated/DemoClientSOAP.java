package tn.wattplan.client.soap.generated;

import java.util.ArrayList;
import java.util.List;

/**
 * Démonstration en console du client SOAP (en plus de l'interface graphique).
 * À lancer APRÈS avoir démarré le serveur SOAP :
 *
 *   mvn -pl wattplan-soap exec:java            (terminal 1)
 *   mvn -pl wattplan-client -Pclient-soap exec:java -Dexec.mainClass=tn.wattplan.client.soap.generated.DemoClientSOAP
 *
 * La classe utilise le proxy généré par wsimport (paquet tn.wattplan.client.generated).
 */
public class DemoClientSOAP {

    public static void main(String[] args) {
        // Appareils : nom, puissanceW, quantité, priorité
        List<String[]> appareils = new ArrayList<>();
        appareils.add(new String[]{"Réfrigérateur", "150", "1", "1"});
        appareils.add(new String[]{"Éclairage LED", "10", "6", "1"});
        appareils.add(new String[]{"Ventilateur", "45", "2", "2"});

        ClientSOAP client = new ClientSOAP();

        System.out.println("Appel SOAP : scénario batterie 1 h courant / 2 h coupure, 3 cycles");
        String resultat = client.simuler("Famille Khabou", 1, 2, 3, "BATTERIE",
                4.2, 5.0, 1.2, appareils);
        System.out.println(resultat);

        System.out.println("Appel SOAP : scénario sans source de secours");
        String resultat2 = client.simuler("Famille Trabelsi", 1, 2, 2, "AUCUNE",
                0, 0, 0, appareils);
        System.out.println(resultat2);
    }
}
