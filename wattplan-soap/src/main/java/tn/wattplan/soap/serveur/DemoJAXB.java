package tn.wattplan.soap.serveur;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import tn.wattplan.commun.AppareilSimule;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.TypeSource;
import tn.wattplan.soap.modele.AppareilXML;
import tn.wattplan.soap.modele.FoyerXML;
import tn.wattplan.soap.modele.SourceXML;

import java.io.File;
import java.io.StringWriter;

/**
 * Démonstration JAXB hors SOAP : conversion objet Java <-> XML.
 * C'est l'étape "échange d'objets métier convertis en XML avec JAXB"
 * demandée dans l'énoncé, sans avoir besoin de lancer le serveur.
 *
 * Lancement :
 *   mvn -pl wattplan-soap exec:java -Dexec.mainClass=tn.wattplan.soap.serveur.DemoJAXB
 */
public class DemoJAXB {

    public static void main(String[] args) throws Exception {

        // ---------- 1. Objet Java -> XML (marshalling) : une DEMANDE ----------
        DemandeSimulation demande = new DemandeSimulation();
        demande.setNomFoyer("Famille Khabou");
        demande.setHeuresCourant(1);
        demande.setHeuresCoupure(2);
        demande.setNombreCycles(3);
        demande.setTypeSource(TypeSource.BATTERIE);
        demande.setReserveDepart(4.2);
        demande.setCapaciteMax(5.0);
        demande.setPuissanceSourceKw(1.2);
        demande.setRendementPourcent(92);
        demande.setAppareils(new AppareilSimule[]{
                new AppareilSimule("Réfrigérateur", 150, 1, 1),
                new AppareilSimule("Éclairage LED", 10, 6, 1)
        });

        JAXBContext contexte = JAXBContext.newInstance(DemandeSimulation.class);
        Marshaller marshaller = contexte.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        StringWriter texte = new StringWriter();
        marshaller.marshal(demande, texte);
        System.out.println("===== DemandeSimulation convertie en XML (JAXB) =====");
        System.out.println(texte);
        File sortie = new File("target/demo-demande.xml");
        sortie.getParentFile().mkdirs();
        marshaller.marshal(demande, sortie);
        System.out.println("(écrit aussi dans target/demo-demande.xml)");

        // ---------- 2. Objet métier SOAP -> XML : un FOYER ----------
        FoyerXML foyer = new FoyerXML();
        foyer.setNom("Famille Khabou");
        foyer.setVille("Sfax");

        AppareilXML frigo = new AppareilXML("Réfrigérateur", 150, 1, 24, 1);
        AppareilXML led = new AppareilXML("Éclairage LED", 10, 6, 5, 1);
        foyer.getAppareils().add(frigo);
        foyer.getAppareils().add(led);

        SourceXML source = new SourceXML();
        source.setType("BATTERIE");
        source.setReserveMaxKwh(5.0);
        source.setReserveActuelleKwh(4.2);
        source.setRendementPourcent(92);
        source.setPuissanceKw(1.2);
        foyer.setSource(source);

        JAXBContext contexte2 = JAXBContext.newInstance(FoyerXML.class);
        Marshaller marshaller2 = contexte2.createMarshaller();
        marshaller2.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        StringWriter texte2 = new StringWriter();
        marshaller2.marshal(foyer, texte2);
        System.out.println("===== FoyerXML converti en XML (JAXB) =====");
        System.out.println(texte2);

        // ---------- 3. XML -> objet Java (unmarshalling) ----------
        FoyerXML relu = (FoyerXML) contexte2.createUnmarshaller()
                .unmarshal(new java.io.StringReader(texte2.toString()));
        System.out.println("===== XML relu en objet Java (unmarshalling) =====");
        System.out.println("Foyer relu : " + relu.getNom()
                + " (" + relu.getAppareils().size() + " appareils, source "
                + relu.getSource().getType() + ")");
    }
}
