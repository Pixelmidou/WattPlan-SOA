package tn.wattplan.commun;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * <h2>Outils XPath (JAXP)</h2>
 *
 * Les deux étapes du cours sont ici :
 * {@code XPathFactory} crée un {@code XPath}, qui compile la requête en
 * {@code XPathExpression}, puis l'évalue sur le document DOM.
 *
 * Deux usages suffisent pour tout le projet :
 * <ul>
 *   <li>{@link #executer} : renvoie les <b>valeurs texte</b> des nœuds trouvés
 *       (par exemple {@code //appareil[@priorite='1']/nom}) ;</li>
 *   <li>{@link #executerNombre} : renvoie un <b>nombre</b> calculé par XPath
 *       (par exemple {@code count(//appareil)} ou {@code sum(//coupure/dureeMinutes)}).</li>
 * </ul>
 * Une requête mal écrite lève {@link XPathExpressionException} : le service REST
 * la traduit en réponse 400 avec le message de l'erreur.
 */
public final class OutilsXPath {

    /** Taille maximale d'un résultat renvoyé à l'interface (protection simple). */
    private static final int MAX_RESULTATS = 500;

    private OutilsXPath() {
        // classe d'outils : on ne l'instancie jamais
    }

    /**
     * Exécute une requête XPath et renvoie les valeurs trouvées sous forme de texte.
     * Exemple : {@code executer(doc, "//appareil[@priorite='1']/nom")}
     * renvoie {@code [Réfrigérateur, Éclairage LED, ...]}.
     */
    public static List<String> executer(Document document, String requete)
            throws XPathExpressionException {
        if (requete == null || requete.isBlank()) {
            throw new IllegalArgumentException("La requête XPath est vide.");
        }

        XPathExpression expression = compiler(requete);
        NodeList noeuds = (NodeList) expression.evaluate(document, XPathConstants.NODESET);

        List<String> resultats = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength() && i < MAX_RESULTATS; i++) {
            Node noeud = noeuds.item(i);
            if (noeud.getNodeType() == Node.ATTRIBUTE_NODE) {
                resultats.add(noeud.getNodeValue());           // attribut : sa valeur
            } else if (noeud.getNodeType() == Node.ELEMENT_NODE) {
                resultats.add(noeud.getTextContent().trim());  // élément : son contenu
            } else {
                resultats.add(noeud.getNodeValue());
            }
        }
        return resultats;
    }

    /**
     * Exécute une requête XPath qui renvoie un nombre.
     * Exemple : {@code executerNombre(doc, "count(//appareil)")} renvoie 13.
     */
    public static double executerNombre(Document document, String requete)
            throws XPathExpressionException {
        if (requete == null || requete.isBlank()) {
            throw new IllegalArgumentException("La requête XPath est vide.");
        }
        return (Double) compiler(requete).evaluate(document, XPathConstants.NUMBER);
    }

    /**
     * Exécute une requête XPath qui renvoie un booléen.
     * Exemple : {@code executerBooleen(doc, "//coupure[@foyerRef='F9']")} renvoie false.
     */
    public static boolean executerBooleen(Document document, String requete)
            throws XPathExpressionException {
        if (requete == null || requete.isBlank()) {
            throw new IllegalArgumentException("La requête XPath est vide.");
        }
        return (Boolean) compiler(requete).evaluate(document, XPathConstants.BOOLEAN);
    }

    /** Compile une requête : étape commune aux trois méthodes. */
    private static XPathExpression compiler(String requete) throws XPathExpressionException {
        XPathFactory factory = XPathFactory.newInstance();
        XPath xpath = factory.newXPath();
        return xpath.compile(requete);
    }
}
