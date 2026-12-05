package tn.wattplan.commun;

import org.w3c.dom.Document;

import java.io.File;
import java.util.List;

/**
 * ============================================================================
 * Démonstration XML / XSD / XPath / XSLT (comme dans le TP1)
 * ============================================================================
 * Cette classe se lance seule (méthode main) et montre, dans l'ordre :
 *   1. l'ouverture du document foyer-exemple.xml (JAXP) ;
 *   2. sa validation par le schéma wattplan.xsd (SchemaFactory + Validator) ;
 *   3. l'exécution d'une série de requêtes XPath (XPathFactory) ;
 *   4. la transformation XSLT en page HTML (TransformerFactory).
 *
 * Lancement : mvn -pl wattplan-commun exec:java -Dexec.mainClass=tn.wattplan.commun.DemoXML
 * (ou clic droit > Run dans IntelliJ sur cette classe)
 */
public class DemoXML {

    public static void main(String[] args) throws Exception {

        // ------------------------------------------------------------------
        // 1. Localisation des fichiers XML et XSD
        //    Ils sont dans src/main/resources/xml et donc copiés dans
        //    target/classes/xml pendant la compilation Maven.
        // ------------------------------------------------------------------
        File dossier = new File("target/classes/xml");
        if (!dossier.exists()) {
            dossier = new File("wattplan-commun/target/classes/xml"); // si lancé depuis la racine
        }

        File fichierXml = new File(dossier, "foyer-exemple.xml");
        File fichierXsd = new File(dossier, "wattplan.xsd");
        File fichierXsl = new File(dossier, "foyer.xsl");

        if (!fichierXml.exists()) {
            System.out.println("Fichier introuvable : " + fichierXml.getAbsolutePath());
            System.out.println("Lancez la commande 'mvn compile' d'abord.");
            return;
        }

        // ------------------------------------------------------------------
        // 2. Ouverture du document XML
        // ------------------------------------------------------------------
        Document document = OutilsXML.charger(fichierXml);
        System.out.println("Document XML chargé : " + fichierXml.getName());

        // ------------------------------------------------------------------
        // 3. Validation par le schéma XSD
        // ------------------------------------------------------------------
        String erreur = OutilsXML.valider(document, fichierXsd);
        if (erreur == null) {
            System.out.println("Validation XSD : DOCUMENT VALIDE");
        } else {
            System.out.println("Validation XSD : DOCUMENT INVALIDE -> " + erreur);
        }
        System.out.println();

        // ------------------------------------------------------------------
        // 4. Requêtes XPath
        // ------------------------------------------------------------------
        System.out.println("================= REQUÊTES XPATH =================");
        String[][] requetes = {
                {"/wattplan/foyer/nom", "noms des foyers"},
                {"/wattplan/foyer[@id='F1']/nom", "nom du foyer F1"},
                {"//appareil[@priorite='1']/nom", "appareils indispensables (P1)"},
                {"/wattplan/foyer[@id='F2']/appareil/nom", "appareils du foyer F2"},
                {"//appareil[puissanceW > 700]/nom", "appareils de plus de 700 W"},
                {"//appareil[quantite > 1]/nom", "appareils en plusieurs exemplaires"},
                {"/wattplan/foyer[sourceSecours/@type='BATTERIE']/nom", "foyers avec batterie"},
                {"/wattplan/foyer[sourceSecours/@type='AUCUNE']/nom", "foyers sans secours"},
                {"//coupure/dureeMinutes", "durées des coupures (minutes)"},
                {"//coupure[dureeMinutes > 120]/quartier", "quartiers avec coupure > 2 h"},
                {"//coupure[@foyerRef='F1']/dureeMinutes", "durées des coupures de F1"},
                {"//appareil[contains(nom, 'é')]/nom", "appareils contenant la lettre é"},
                {"//foyer[@id='F1']/appareil[last()]/nom", "dernier appareil du foyer F1"},
                {"/wattplan/foyer[1]/nom", "premier foyer du document"},
                {"//coupure[commentaire]/commentaire", "commentaires des coupures"}
        };

        for (String[] r : requetes) {
            List<String> resultats = OutilsXPath.executer(document, r[0]);
            System.out.println("XPath : " + r[0]);
            System.out.println("        (" + r[1] + ")");
            System.out.println("        -> " + resultats);
            System.out.println();
        }

        // Requêtes qui renvoient un nombre
        double nbAppareils = OutilsXPath.executerNombre(document, "count(//appareil)");
        double totalMinutes = OutilsXPath.executerNombre(document, "sum(//coupure/dureeMinutes)");
        double puissanceF1 = OutilsXPath.executerNombre(document,
                "sum(/wattplan/foyer[@id='F1']/appareil/puissanceW)");
        System.out.println("count(//appareil)                                    = " + (int) nbAppareils);
        System.out.println("sum(//coupure/dureeMinutes)                          = " + (int) totalMinutes);
        System.out.println("sum(/wattplan/foyer[@id='F1']/appareil/puissanceW)   = " + (int) puissanceF1);
        System.out.println();

        // ------------------------------------------------------------------
        // 5. Transformation XSLT -> HTML (écrit dans target/xml/foyers.html)
        // ------------------------------------------------------------------
        if (fichierXsl.exists()) {
            String html = OutilsXML.transformer(document, fichierXsl);
            File sortie = new File("target/xml");
            sortie.mkdirs();
            java.nio.file.Files.writeString(
                    new File(sortie, "foyers.html").toPath(), html);
            System.out.println("Transformation XSLT : target/xml/foyers.html généré ("
                    + html.length() + " caractères).");
        }
    }
}
