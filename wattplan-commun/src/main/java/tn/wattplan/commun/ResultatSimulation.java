package tn.wattplan.commun;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.io.Serializable;

/**
 * Résultat complet d'une simulation, renvoyé au client.
 *
 * IMPORTANT : ce résultat est une ESTIMATION THÉORIQUE calculée avec des
 * formules simples (puissance x durée). L'application ne prédit pas les
 * coupures et ne garantit pas la sécurité d'une installation électrique.
 */
@XmlRootElement(name = "resultatSimulation")
@XmlAccessorType(XmlAccessType.FIELD)
public class ResultatSimulation implements Serializable {

    // "OK" = simulation complète ; "INCOMPLET" = réserve vidée en cours de route
    private String statut;

    private String message;

    private String nomFoyer;

    // Puissance totale de tous les appareils (kW)
    private double puissanceTotaleKw;

    // Énergie demandée pendant UNE coupure : uniquement les appareils P1 (kWh)
    private double energieP1ParCoupureKwh;

    // Puissance des appareils P1P2 = appareils qui demandent de l'énergie pour être rechargés
    private double puissanceP1P2Kw;

    // Énergie nécessaire pour recharger les appareils P1 et P2 pendant la reprise (kWh)
    private double energieRechargeRequiseKwh;

    // Énergie que la source peut réellement fournir pendant une reprise (kWh)
    private double energieFournieParRepriseKwh;

    // Énergie totale consommée sur l'ensemble des coupures (kWh)
    private double energieTotaleCoupuresKwh;

    // Réserve restante à la fin de la simulation (kWh batterie, litres groupe, -1 si aucune source)
    private double reserveFinale;

    // Avec une batterie : la source a-t-elle couvert toutes les coupures ?
    private boolean toutesCoupuresCouvertes;

    // Remarque sur la puissance (ex : source trop faible pour les appareils P1)
    private String alertePuissance;

    // Nombre de cycles réellement simulés
    private int cyclesSimules;

    private CycleResultat[] cycles = new CycleResultat[0];

    // Détail par foyer quand la simulation compare plusieurs foyers
    private BilanFoyer[] bilans = new BilanFoyer[0];

    public ResultatSimulation() {
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public double getPuissanceP1P2Kw() {
        return puissanceP1P2Kw;
    }

    public void setPuissanceP1P2Kw(double puissanceP1P2Kw) {
        this.puissanceP1P2Kw = puissanceP1P2Kw;
    }

    public double getEnergieRechargeRequiseKwh() {
        return energieRechargeRequiseKwh;
    }

    public void setEnergieRechargeRequiseKwh(double energieRechargeRequiseKwh) {
        this.energieRechargeRequiseKwh = energieRechargeRequiseKwh;
    }

    public double getEnergieFournieParRepriseKwh() {
        return energieFournieParRepriseKwh;
    }

    public void setEnergieFournieParRepriseKwh(double energieFournieParRepriseKwh) {
        this.energieFournieParRepriseKwh = energieFournieParRepriseKwh;
    }

    public double getEnergieTotaleCoupuresKwh() {
        return energieTotaleCoupuresKwh;
    }

    public void setEnergieTotaleCoupuresKwh(double energieTotaleCoupuresKwh) {
        this.energieTotaleCoupuresKwh = energieTotaleCoupuresKwh;
    }

    public double getReserveFinale() {
        return reserveFinale;
    }

    public void setReserveFinale(double reserveFinale) {
        this.reserveFinale = reserveFinale;
    }

    public boolean isToutesCoupuresCouvertes() {
        return toutesCoupuresCouvertes;
    }

    public void setToutesCoupuresCouvertes(boolean toutesCoupuresCouvertes) {
        this.toutesCoupuresCouvertes = toutesCoupuresCouvertes;
    }

    public String getAlertePuissance() {
        return alertePuissance;
    }

    public void setAlertePuissance(String alertePuissance) {
        this.alertePuissance = alertePuissance;
    }

    public int getCyclesSimules() {
        return cyclesSimules;
    }

    public void setCyclesSimules(int cyclesSimules) {
        this.cyclesSimules = cyclesSimules;
    }

    public CycleResultat[] getCycles() {
        return cycles;
    }

    public void setCycles(CycleResultat[] cycles) {
        this.cycles = cycles;
    }

    public BilanFoyer[] getBilans() {
        return bilans;
    }

    public void setBilans(BilanFoyer[] bilans) {
        this.bilans = bilans;
    }
}
