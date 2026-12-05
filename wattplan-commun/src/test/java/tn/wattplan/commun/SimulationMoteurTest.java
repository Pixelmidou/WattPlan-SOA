package tn.wattplan.commun;

import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests unitaires du moteur de calcul.
 * Les nombres attendus sont calculés à la main (voir les commentaires).
 * Lancer :  mvn test
 */
class SimulationMoteurTest {

    private final SimulationMoteur moteur = new SimulationMoteur();

    /** Construit la demande correspondant au foyer 1 du fichier XML. */
    private DemandeSimulation demandeBatterie() {
        DemandeSimulation d = new DemandeSimulation();
        d.setNomFoyer("Famille Khabou");
        d.setHeuresCourant(1);
        d.setHeuresCoupure(2);
        d.setNombreCycles(3);
        d.setTypeSource(TypeSource.BATTERIE);
        d.setCapaciteMax(5.0);
        d.setReserveDepart(4.2);
        d.setPuissanceSourceKw(1.2);
        d.setRendementPourcent(92);

        AppareilSimule[] appareils = {
                new AppareilSimule("Réfrigérateur", 150, 1, 1),   // P1 : 0,15 kW
                new AppareilSimule("Éclairage LED", 10, 6, 1),    // P1 : 0,06 kW
                new AppareilSimule("Ventilateur", 45, 2, 2),      // P2 : 0,09 kW
                new AppareilSimule("Box internet", 12, 1, 2),     // P2 : 0,012 kW
                new AppareilSimule("Télévision", 90, 1, 3)        // P3 : 0,09 kW
        };
        d.setAppareils(appareils);
        return d;
    }

    @Test
    void batterieCouvreTroisCycles() {
        ResultatSimulation r = moteur.simuler(demandeBatterie());

        // P1 = 0,15 + 0,06 = 0,21 kW -> 0,42 kWh par coupure de 2 h
        assertEquals(0.42, r.getEnergieP1ParCoupureKwh(), 0.0001);

        // P1+P2 = 0,21 + 0,102 = 0,312 kW -> 0,312 kWh de recharge pendant 1 h
        assertEquals(0.312, r.getEnergieRechargeRequiseKwh(), 0.0001);
        assertEquals(0.312, r.getEnergieFournieParRepriseKwh(), 0.0001);

        assertEquals("OK", r.getStatut());
        assertEquals(3, r.getCyclesSimules());
        assertTrue(r.isToutesCoupuresCouvertes());

        // Cycle 1 : 4,2 - 0,42 = 3,78 puis recharge +0,312 -> 4,092
        assertEquals(4.092, r.getCycles()[0].getReserveRestante(), 0.0001);
        // Cycle 2 : 4,092 - 0,42 = 3,672 puis +0,312 -> 3,984
        // Cycle 3 : 3,984 - 0,42 = 3,564 puis +0,312 -> 3,876
        assertEquals(3.876, r.getReserveFinale(), 0.0001);

        // Énergie totale des coupures : 3 x 0,42 = 1,26 kWh
        assertEquals(1.26, r.getEnergieTotaleCoupuresKwh(), 0.0001);
    }

    @Test
    void batterieInsuffisanteDonneResultatIncomplet() {
        DemandeSimulation d = demandeBatterie();
        d.setCapaciteMax(1.0);
        d.setReserveDepart(0.5);
        d.setPuissanceSourceKw(0); // le chargeur ne recharge rien pendant la reprise

        ResultatSimulation r = moteur.simuler(d);

        // Cycle 1 : 0,5 - 0,42 = 0,08 (couvert). Cycle 2 : 0,08 < 0,42 -> échec.
        assertEquals("INCOMPLET", r.getStatut());
        assertEquals(2, r.getCyclesSimules());
        assertFalse(r.isToutesCoupuresCouvertes());
        assertFalse(r.getCycles()[1].isCouverte());
        assertTrue(r.getMessage().contains("incomplet"));
    }

    @Test
    void groupeElectrogeneConsommeDuCarburant() {
        DemandeSimulation d = new DemandeSimulation();
        d.setNomFoyer("Famille Lamouchi");
        d.setHeuresCourant(1);
        d.setHeuresCoupure(2);
        d.setNombreCycles(3);
        d.setTypeSource(TypeSource.GROUPE);
        d.setCapaciteMax(20);        // réservoir de 20 L
        d.setReserveDepart(80);      // 80 % -> 16 L
        d.setConsommationLitresHeure(1.5);
        d.setPuissanceSourceKw(3.0);

        AppareilSimule[] appareils = {
                new AppareilSimule("Réfrigérateur", 200, 1, 1),   // P1 : 0,2 kW
                new AppareilSimule("Pompe à eau", 750, 1, 1),     // P1 : 0,75 kW
                new AppareilSimule("Climatiseur", 1200, 1, 2)     // P2 : 1,2 kW
        };
        d.setAppareils(appareils);

        ResultatSimulation r = moteur.simuler(d);

        // P1 = 0,95 kW -> 1,9 kWh par coupure de 2 h
        assertEquals(1.9, r.getEnergieP1ParCoupureKwh(), 0.0001);

        // litres nécessaires = 1,9 kWh / 3 kW x 1,5 L/h = 0,95 L
        // Cycle 1 : 16 - 0,95 = 15,05 ; recharge = 1,075 L -> 16,125 L
        assertEquals(16.125, r.getCycles()[0].getReserveRestante(), 0.0001);
        assertEquals("OK", r.getStatut());
        assertEquals(3, r.getCyclesSimules());
        // Cycle 3 : 16,25 - 0,95 + 1,075 = 16,375 L
        assertEquals(16.375, r.getReserveFinale(), 0.0001);
    }

    @Test
    void aucuneSourceNeFournitRien() {
        DemandeSimulation d = demandeBatterie();
        d.setTypeSource(TypeSource.AUCUNE);

        ResultatSimulation r = moteur.simuler(d);

        assertEquals("INCOMPLET", r.getStatut());
        assertEquals(0, r.getEnergieFournieParRepriseKwh(), 0.0001);
        assertEquals(-1, r.getReserveFinale(), 0.0001);
        assertEquals(3, r.getCyclesSimules());
        assertFalse(r.getCycles()[0].isCouverte());
        assertTrue(r.getMessage().contains("Aucune source"));
    }

    @Test
    void verifierRefuseLesParametresInvalides() {
        DemandeSimulation d = demandeBatterie();
        d.setHeuresCoupure(0);
        assertThrows(IllegalArgumentException.class, () -> moteur.simuler(d));

        DemandeSimulation d2 = demandeBatterie();
        d2.getAppareils()[0].setPriorite(4);
        assertThrows(IllegalArgumentException.class, () -> moteur.simuler(d2));

        DemandeSimulation d3 = new DemandeSimulation();
        d3.setTypeSource(TypeSource.GROUPE);
        d3.setReserveDepart(150); // pourcentage impossible
        d3.setHeuresCoupure(2);
        d3.setAppareils(new AppareilSimule[]{new AppareilSimule("Test", 100, 1, 1)});
        assertThrows(IllegalArgumentException.class, () -> moteur.simuler(d3));
    }

    @Test
    void comparaisonDeDeuxFoyers() {
        // Le foyer A a un petit réfrigérateur, le foyer B a un gros réfrigérateur
        AppareilSimule[] foyerA = {new AppareilSimule("Petit frigo", 120, 1, 1)};
        AppareilSimule[] foyerB = {new AppareilSimule("Grand frigo", 400, 1, 1)};

        DemandeSimulation source = demandeBatterie();
        source.setNombreCycles(2);

        ResultatSimulation r = moteur.simulerFoyers(
                new String[]{"Foyer A", "Foyer B"},
                new AppareilSimule[][]{foyerA, foyerB},
                source);

        assertEquals(2, r.getBilans().length);
        assertEquals(0.24, r.getBilans()[0].getEnergieP1ParCoupureKwh(), 0.0001); // 0,12 kW x 2 h
        assertEquals(0.8, r.getBilans()[1].getEnergieP1ParCoupureKwh(), 0.0001);  // 0,4 kW x 2 h
    }

    @Test
    void xmlValideEtXPath() throws Exception {
        File xml = new File("src/main/resources/xml/foyer-exemple.xml");
        File xsd = new File("src/main/resources/xml/wattplan.xsd");

        org.w3c.dom.Document doc = OutilsXML.charger(xml);
        assertEquals(null, OutilsXML.valider(doc, xsd)); // document valide

        assertEquals(13, (int) OutilsXPath.executerNombre(doc, "count(//appareil)"));
        assertEquals(840, (int) OutilsXPath.executerNombre(doc, "sum(//coupure/dureeMinutes)"));
        assertEquals(3, OutilsXPath.executer(doc, "/wattplan/foyer/nom").size());
        assertEquals("Famille Khabou",
                OutilsXPath.executer(doc, "/wattplan/foyer[@id='F1']/nom").get(0));
    }
    /**
     * Vérifie que le cas "aucune source" ne renvoie jamais une réserve
     * positive : -1 est la convention « pas de réserve » et l'énergie
     * réellement fournie doit valoir 0 (et non l'énergie demandée).
     */
    @Test
    void aucuneSourceNeRenvoiePasDeReservePositive() {
        DemandeSimulation d = demandeBatterie();
        d.setTypeSource(TypeSource.AUCUNE);

        ResultatSimulation r = moteur.simuler(d);

        assertEquals("INCOMPLET", r.getStatut());
        assertFalse(r.isToutesCoupuresCouvertes());
        assertEquals(-1, r.getReserveFinale(), 0.0001);
        assertEquals(0, r.getEnergieTotaleCoupuresKwh(), 0.0001);  // rien n'a été fourni
        assertEquals(0.42, r.getEnergieP1ParCoupureKwh(), 0.0001); // mais le besoin est affiché
    }

    /**
     * Le type de source absent (champ non envoyé dans le JSON) doit être
     * traité comme AUCUNE, sans provoquer d'exception.
     */
    @Test
    void typeSourceAbsentTraiteCommeAucune() {
        DemandeSimulation d = demandeBatterie();
        d.setTypeSource(null);

        ResultatSimulation r = moteur.simuler(d);

        assertEquals("INCOMPLET", r.getStatut());
        assertEquals(-1, r.getReserveFinale(), 0.0001);
    }
}
