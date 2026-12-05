package tn.wattplan.commun;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

import java.io.Serializable;

/**
 * Résultat d'UN cycle (une période de courant + une période de coupure).
 * Exemple : cycle 1 : 1 h de courant (recharge), puis 2 h de coupure (décharge).
 */
@XmlAccessorType(XmlAccessType.FIELD)
public class CycleResultat implements Serializable {

    private int numero;

    // Énergie fournie par la source pendant la coupure (kWh)
    private double energieCoupureKwh;

    // Énergie remise dans la réserve pendant la reprise du courant (kWh)
    private double energieRechargeeKwh;

    // Réserve restante à la fin du cycle (kWh pour une batterie, litres pour un groupe ; -1 si aucune source)
    private double reserveRestante;

    // La coupure a-t-elle été entièrement couverte par la source ? (non = résultat incomplet)
    private boolean couverte;

    // Message lisible expliquant ce qui s'est passé pour ce cycle
    private String commentaire;

    public CycleResultat() {
    }

    public CycleResultat(int numero, double energieCoupureKwh, double energieRechargeeKwh,
                         double reserveRestante, boolean couverte, String commentaire) {
        this.numero = numero;
        this.energieCoupureKwh = energieCoupureKwh;
        this.energieRechargeeKwh = energieRechargeeKwh;
        this.reserveRestante = reserveRestante;
        this.couverte = couverte;
        this.commentaire = commentaire;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public double getEnergieCoupureKwh() {
        return energieCoupureKwh;
    }

    public void setEnergieCoupureKwh(double energieCoupureKwh) {
        this.energieCoupureKwh = energieCoupureKwh;
    }

    public double getEnergieRechargeeKwh() {
        return energieRechargeeKwh;
    }

    public void setEnergieRechargeeKwh(double energieRechargeeKwh) {
        this.energieRechargeeKwh = energieRechargeeKwh;
    }

    public double getReserveRestante() {
        return reserveRestante;
    }

    public void setReserveRestante(double reserveRestante) {
        this.reserveRestante = reserveRestante;
    }

    public boolean isCouverte() {
        return couverte;
    }

    public void setCouverte(boolean couverte) {
        this.couverte = couverte;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }
}
