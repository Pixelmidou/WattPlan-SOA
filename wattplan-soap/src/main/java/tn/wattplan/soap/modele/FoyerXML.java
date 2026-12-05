package tn.wattplan.soap.modele;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/**
 * Un foyer échangé dans les messages SOAP.
 * @XmlRootElement : cette classe peut être la racine d'un document XML
 *                   (utile pour la méthode obtenirXmlFoyer qui renvoie du XML).
 * @XmlAccessorType(FIELD) : JAXB lit les annotations sur les champs.
 */
@XmlRootElement(name = "foyer")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "foyerXML")
public class FoyerXML {

    // Identifiant en base (0 quand le foyer n'est pas encore enregistré)
    private Long id;

    @XmlElement(required = true)
    private String nom;

    private String ville;

    // Liste des appareils du foyer
    private List<AppareilXML> appareils = new ArrayList<>();

    // Source de secours du foyer
    private SourceXML source = new SourceXML();

    public FoyerXML() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public List<AppareilXML> getAppareils() {
        return appareils;
    }

    public void setAppareils(List<AppareilXML> appareils) {
        this.appareils = appareils;
    }

    public SourceXML getSource() {
        return source;
    }

    public void setSource(SourceXML source) {
        this.source = source;
    }
}
