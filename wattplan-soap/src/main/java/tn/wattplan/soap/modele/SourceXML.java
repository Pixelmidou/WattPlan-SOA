package tn.wattplan.soap.modele;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Source de secours échangée dans les messages SOAP (convertie en XML par JAXB).
 * Le champ "type" vaut "BATTERIE", "GROUPE" ou "AUCUNE".
 *
 * Seuls les champs utiles au type choisi sont renseignés (les autres restent à 0) :
 *   BATTERIE : reserveMaxKwh, reserveActuelleKwh, rendementPourcent, puissanceKw (chargeur)
 *   GROUPE   : capaciteReservoirLitres, reserveActuellePourcent,
 *              consommationLitresHeure, puissanceKw (groupe)
 *   AUCUNE   : aucun champ
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "sourceXML")
public class SourceXML {

    private String type = "AUCUNE";

    // --- Batterie ---
    private double reserveMaxKwh;
    private double reserveActuelleKwh;
    private double rendementPourcent = 100;

    // --- Groupe ---
    private double capaciteReservoirLitres;
    private double reserveActuellePourcent;
    private double consommationLitresHeure;

    // --- Communs (puissance du chargeur ou du groupe, en kW) ---
    private double puissanceKw;

    public SourceXML() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getReserveMaxKwh() {
        return reserveMaxKwh;
    }

    public void setReserveMaxKwh(double reserveMaxKwh) {
        this.reserveMaxKwh = reserveMaxKwh;
    }

    public double getReserveActuelleKwh() {
        return reserveActuelleKwh;
    }

    public void setReserveActuelleKwh(double reserveActuelleKwh) {
        this.reserveActuelleKwh = reserveActuelleKwh;
    }

    public double getRendementPourcent() {
        return rendementPourcent;
    }

    public void setRendementPourcent(double rendementPourcent) {
        this.rendementPourcent = rendementPourcent;
    }

    public double getCapaciteReservoirLitres() {
        return capaciteReservoirLitres;
    }

    public void setCapaciteReservoirLitres(double capaciteReservoirLitres) {
        this.capaciteReservoirLitres = capaciteReservoirLitres;
    }

    public double getReserveActuellePourcent() {
        return reserveActuellePourcent;
    }

    public void setReserveActuellePourcent(double reserveActuellePourcent) {
        this.reserveActuellePourcent = reserveActuellePourcent;
    }

    public double getConsommationLitresHeure() {
        return consommationLitresHeure;
    }

    public void setConsommationLitresHeure(double consommationLitresHeure) {
        this.consommationLitresHeure = consommationLitresHeure;
    }

    public double getPuissanceKw() {
        return puissanceKw;
    }

    public void setPuissanceKw(double puissanceKw) {
        this.puissanceKw = puissanceKw;
    }
}
