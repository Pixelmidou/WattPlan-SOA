package tn.wattplan.commun;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;

/**
 * Un appareil décrit UNIQUEMENT pour une simulation.
 * (Il n'est pas stocké en base : c'est un objet de transport entre le client,
 *  le service REST / SOAP et le moteur de calcul.)
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class AppareilSimule implements Serializable {

    private String nom;

    // Puissance d'un appareil, en watts
    private double puissanceW;

    // Nombre d'appareils identiques
    private int quantite = 1;

    // Priorité : 1 = indispensable, 2 = important, 3 = confort
    private int priorite = 1;

    public AppareilSimule() {
    }

    public AppareilSimule(String nom, double puissanceW, int quantite, int priorite) {
        this.nom = nom;
        this.puissanceW = puissanceW;
        this.quantite = quantite;
        this.priorite = priorite;
    }

    /** Puissance totale de cet appareil, en kiloWatts. */
    public double puissanceKw() {
        return puissanceW * quantite / 1000.0;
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

    public int getPriorite() {
        return priorite;
    }

    public void setPriorite(int priorite) {
        this.priorite = priorite;
    }
}
