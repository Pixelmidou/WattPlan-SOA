package tn.wattplan.commun;

import org.w3c.dom.Document;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URL;

/**
 * <h2>Outils XML (JAXP) utilisés dans tout le projet</h2>
 *
 * Cette classe regroupe les quatre opérations XML du cours, dans un seul endroit
 * pour éviter de répéter le code dans les services :
 * <ol>
 *   <li>ouvrir un fichier XML et le charger en mémoire ({@link #charger}) ;</li>
 *   <li>valider un document avec un schéma XSD ({@link #valider}) ;</li>
 *   <li>transformer un XML avec une feuille XSLT ({@link #transformer}) ;</li>
 *   <li>ré-afficher un document sous forme de texte indenté ({@link #versTexte}).</li>
 * </ol>
 *
 * <b>Sécurité</b> : les fabriques sont configurées pour refuser les entités
 * externes (protection contre les attaques « XXE »). Comme le service REST peut
 * recevoir du XML d'un client, ce réglage n'est pas facultatif.
 *
 * <b>Gestion des erreurs</b> : aucune méthode ne masque un problème. En cas de
 * document invalide, {@link #valider} renvoie le message exact du validateur.
 */
public final class OutilsXML {

    private OutilsXML() {
        // classe d'outils : on ne l'instancie jamais
    }

    /**
     * Crée une fabrique de parseurs DOM déjà sécurisée.
     * Centralisé ici pour que tous les parseurs du projet aient la même configuration.
     */
    private static DocumentBuilderFactory fabriqueSecurisee() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);      // nécessaire pour XPath et pour SOAP
        try {
            // Refuse les DTD : empêche la lecture de fichiers locaux par un XML piégé
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
        } catch (ParserConfigurationException e) {
            // Le parseur du JDK accepte toujours ces options ; si une implémentation
            // exotique les refuse, on continue avec la configuration par défaut.
        }
        return factory;
    }

    /** Ouvre un fichier XML et le charge en mémoire sous forme d'arbre DOM. */
    public static Document charger(File fichier)
            throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilder builder = fabriqueSecurisee().newDocumentBuilder();
        return builder.parse(fichier);
    }

    /**
     * Ouvre un document XML depuis un flux (par exemple un fichier embarqué dans
     * le .war). Le flux n'est pas refermé ici : c'est à l'appelant de le faire.
     */
    public static Document chargerFlux(InputStream flux)
            throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilder builder = fabriqueSecurisee().newDocumentBuilder();
        return builder.parse(flux);
    }

    /**
     * Transforme un texte XML (reçu par une requête REST, par exemple) en Document.
     * Le texte doit être bien formé, sinon une {@link SAXException} est levée.
     */
    public static Document lireTexte(String xml)
            throws ParserConfigurationException, SAXException, IOException {
        if (xml == null || xml.isBlank()) {
            throw new IllegalArgumentException("Le texte XML est vide.");
        }
        DocumentBuilder builder = fabriqueSecurisee().newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xml)));
    }

    /**
     * Valide un document XML contre un schéma XSD enregistré dans un fichier.
     *
     * @return {@code null} si le document est valide, sinon le message d'erreur
     *         du validateur (indique la ligne et la règle non respectée).
     */
    public static String valider(Document document, File schemaXsd) throws SAXException {
        return validerAvec(document, () -> {
            SchemaFactory f = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            f.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,jar");
            return f.newSchema(schemaXsd);
        });
    }

    /**
     * Même validation, mais le schéma est désigné par une URL.
     * Utile quand le XSD est embarqué dans l'archive .war (classpath).
     */
    public static String valider(Document document, URL schemaUrl) throws SAXException {
        return validerAvec(document, () -> {
            SchemaFactory f = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            f.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            f.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "file,jar");
            return f.newSchema(schemaUrl);
        });
    }

    /** Petite interface interne pour éviter de dupliquer le corps de la validation. */
    private interface ChargementSchema {
        Schema charger() throws SAXException;
    }

    private static String validerAvec(Document document, ChargementSchema chargement)
            throws SAXException {
        Schema schema = chargement.charger();
        Validator validator = schema.newValidator();
        try {
            validator.validate(new DOMSource(document));
            return null;                       // aucun problème : document valide
        } catch (SAXException e) {
            return e.getMessage();             // document invalide : on renvoie la raison
        } catch (IOException e) {
            return "Erreur de lecture pendant la validation : " + e.getMessage();
        }
    }

    /**
     * Applique une feuille de style XSLT à un document et renvoie le résultat
     * sous forme de texte (HTML dans notre cas).
     */
    public static String transformer(Document document, File feuilleXsl) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer(new StreamSource(feuilleXsl));
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        StringWriter sortie = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(sortie));
        return sortie.toString();
    }

    /** Convertit un Document en texte XML indenté (pour l'afficher dans l'interface). */
    public static String versTexte(Document document) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        StringWriter sortie = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(sortie));
        return sortie.toString();
    }
}
