package tn.wattplan.commun;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.io.Serializable;

/**
 * Paramètres vérifiés d'une simulation :
 * - les durées (heures de courant / de coupure / nombre de cycles)
 * - la source de secours avec sa réserve de départ
 * - les appareils classés par priorité
 *
 * C'est un objet simple (POJO) : il est envoyé au service SOAP en XML
 * (grâce à JAXB) et au service REST en JSON (grâce à Jersey/JSON-B).
 */
@XmlRootElement(name = "demandeSimulation")
@XmlAccessorType(XmlAccessType.FIELD)
public class DemandeSimulation implements Serializable {

    private String nomFoyer;

    // Exemple : 1 heure de courant puis 2 heures de coupure
    private double heuresCourant = 1;
    private double heuresCoupure = 2;
    private int nombreCycles = 3;

    private TypeSource typeSource = TypeSource.AUCUNE;

    // Batterie : réserve actuelle en kWh
    // Groupe   : réserve actuelle en pourcentage (0 à 100)
    private double reserveDepart;

    // Batterie : capacité maximale en kWh. Groupe : taille du réservoir en litres.
    private double capaciteMax;

    // Batterie : puissance du chargeur en kW. Groupe : puissance du groupe en kW.
    private double puissanceSourceKw;

    // Batterie uniquement : rendement de l'installation en pourcentage
    private double rendementPourcent = 100;

    // Groupe uniquement : consommation à pleine charge en litres par heure
    private double consommationLitresHeure;

    private AppareilSimule[] appareils = new AppareilSimule[0];

    public DemandeSimulation() {
    }

    public String getNomFoyer() {
        return nomFoyer;
    }

    public void setNomFoyer(String nomFoyer) {
        this.nomFoyer = nomFoyer;
    }

    public double getHeuresCourant() {
        return heuresCourant;
    }

    public void setHeuresCourant(double heuresCourant) {
        this.heuresCourant = heuresCourant;
    }

    public double getHeuresCoupure() {
        return heuresCoupure;
    }

    public void setHeuresCoupure(double heuresCoupure) {
        this.heuresCoupure = heuresCoupure;
    }

    public int getNombreCycles() {
        return nombreCycles;
    }

    public void setNombreCycles(int nombreCycles) {
        this.nombreCycles = nombreCycles;
    }

    public TypeSource getTypeSource() {
        return typeSource;
    }

    public void setTypeSource(TypeSource typeSource) {
        this.typeSource = typeSource;
    }

    public double getReserveDepart() {
        return reserveDepart;
    }

    public void setReserveDepart(double reserveDepart) {
        this.reserveDepart = reserveDepart;
    }

    public double getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(double capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public double getPuissanceSourceKw() {
        return puissanceSourceKw;
    }

    public void setPuissanceSourceKw(double puissanceSourceKw) {
        this.puissanceSourceKw = puissanceSourceKw;
    }

    public double getRendementPourcent() {
        return rendementPourcent;
    }

    public void setRendementPourcent(double rendementPourcent) {
        this.rendementPourcent = rendementPourcent;
    }

    public double getConsommationLitresHeure() {
        return consommationLitresHeure;
    }

    public void setConsommationLitresHeure(double consommationLitresHeure) {
        this.consommationLitresHeure = consommationLitresHeure;
    }

    public AppareilSimule[] getAppareils() {
        return appareils;
    }

    public void setAppareils(AppareilSimule[] appareils) {
        this.appareils = appareils;
    }
}
