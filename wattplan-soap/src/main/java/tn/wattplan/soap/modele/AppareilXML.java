package tn.wattplan.soap.modele;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Un appareil échangé dans les messages SOAP, converti automatiquement en XML
 * par JAXB (annotations @XmlType / @XmlElement / @XmlAccessorType).
 *
 * Exemple de XML produit dans la requête SOAP :
 *   <appareil>
 *       <nom>Réfrigérateur</nom>
 *       <puissanceW>150.0</puissanceW>
 *       <quantite>1</quantite>
 *       <heuresParJour>24.0</heuresParJour>
 *       <priorite>1</priorite>
 *   </appareil>
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "appareilXML")
public class AppareilXML {

    @XmlElement(required = true)
    private String nom;

    private double puissanceW;
    private int quantite = 1;
    private double heuresParJour;
    private int priorite = 1;

    // Constructeur vide obligatoire pour JAXB
    public AppareilXML() {
    }

    public AppareilXML(String nom, double puissanceW, int quantite,
                       double heuresParJour, int priorite) {
        this.nom = nom;
        this.puissanceW = puissanceW;
        this.quantite = quantite;
        this.heuresParJour = heuresParJour;
        this.priorite = priorite;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public double getPuissanceW() {
        return puissanceW;
    }

    public void setPuissanceW(double puissanceW) {
        this.puissanceW = puissanceW;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getHeuresParJour() {
        return heuresParJour;
    }

    public void setHeuresParJour(double heuresParJour) {
        this.heuresParJour = heuresParJour;
    }

    public int getPriorite() {
        return priorite;
    }

    public void setPriorite(int priorite) {
        this.priorite = priorite;
    }
}
