package tn.wattplan.commun;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;

/**
 * Bilan d'UN foyer dans un scénario donné (liste d'appareils + source).
 * Il sert à comparer les foyers, ou les scénarios d'un même foyer,
 * sans mélanger les résultats.
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class BilanFoyer implements Serializable {

    private String nomFoyer;

    // Puissance totale des appareils du foyer en kW
    private double puissanceTotaleKw;

    // Énergie demandée par les appareils P1 pendant une coupure de référence (kWh)
    private double energieP1ParCoupureKwh;

    // Énergie demandée par les appareils P2+P3 pendant la reprise du courant (kWh)
    private double energieRepriseKwh;

    // Nombre de cycles couverts entièrement par la source (0 si aucune source)
    private int cyclesCouverts;

    // Message résumant la situation du foyer
    private String commentaire;

    public BilanFoyer() {
    }

    public BilanFoyer(String nomFoyer, double puissanceTotaleKw, double energieP1ParCoupureKwh,
                      double energieRepriseKwh, int cyclesCouverts, String commentaire) {
        this.nomFoyer = nomFoyer;
        this.puissanceTotaleKw = puissanceTotaleKw;
        this.energieP1ParCoupureKwh = energieP1ParCoupureKwh;
        this.energieRepriseKwh = energieRepriseKwh;
        this.cyclesCouverts = cyclesCouverts;
        this.commentaire = commentaire;
    }

    public String getNomFoyer() {
        return nomFoyer;
    }

    public void setNomFoyer(String nomFoyer) {
        this.nomFoyer = nomFoyer;
    }

    public double getPuissanceTotaleKw() {
        return puissanceTotaleKw;
    }

    public void setPuissanceTotaleKw(double puissanceTotaleKw) {
        this.puissanceTotaleKw = puissanceTotaleKw;
    }

    public double getEnergieP1ParCoupureKwh() {
        return energieP1ParCoupureKwh;
    }

    public void setEnergieP1ParCoupureKwh(double energieP1ParCoupureKwh) {
        this.energieP1ParCoupureKwh = energieP1ParCoupureKwh;
    }

    public double getEnergieRepriseKwh() {
        return energieRepriseKwh;
    }

    public void setEnergieRepriseKwh(double energieRepriseKwh) {
        this.energieRepriseKwh = energieRepriseKwh;
    }

    public int getCyclesCouverts() {
        return cyclesCouverts;
    }

    public void setCyclesCouverts(int cyclesCouverts) {
        this.cyclesCouverts = cyclesCouverts;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
