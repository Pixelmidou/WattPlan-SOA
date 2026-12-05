package tn.wattplan.commun;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;

/**
 * Source de secours d'un foyer : batterie, groupe électrogène ou aucune.
 *
 * Champs utilisés selon le type :
 *
 *  BATTERIE :
 *    - reserveMaxKwh          : capacité maximale de la batterie (kWh)
 *    - reserveActuelle        : charge actuelle de la batterie (kWh)
 *    - rendementPourcent      : rendement de l'installation (information affichée)
 *    - puissanceSourceKw      : puissance du chargeur (kW) -> recharge pendant la reprise
 *
 *  GROUPE :
 *    - capaciteReservoirLitres: taille du réservoir de carburant (litres)
 *    - reserveActuelle        : niveau actuel du réservoir en POURCENTAGE (0 à 100)
 *    - consommationLitresHeure: consommation du groupe à pleine charge (L/h)
 *    - puissanceSourceKw      : puissance nominale du groupe (kW)
 *
 *  AUCUNE : les champs ne sont pas utilisés.
 */
@Entity
@Table(name = "source_secours")
public class SourceSecours implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TypeSource type = TypeSource.AUCUNE;

    @Column(nullable = false)
    private double reserveMaxKwh;

    // Pour BATTERIE : kWh restants. Pour GROUPE : pourcentage restant (0-100).
    @Column(nullable = false)
    private double reserveActuelle;

    @Column(nullable = false)
    private double rendementPourcent = 100;

    private Double capaciteReservoirLitres;

    private Double consommationLitresHeure;

    @Column(nullable = false)
    private double puissanceSourceKw;

    @Column(name = "foyer_id", nullable = false)
    private Long foyerId;

    public SourceSecours() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeSource getType() {
        return type;
    }

    public void setType(TypeSource type) {
        this.type = type;
    }

    public double getReserveMaxKwh() {
        return reserveMaxKwh;
    }

    public void setReserveMaxKwh(double reserveMaxKwh) {
        this.reserveMaxKwh = reserveMaxKwh;
    }

    public double getReserveActuelle() {
        return reserveActuelle;
    }

    public void setReserveActuelle(double reserveActuelle) {
        this.reserveActuelle = reserveActuelle;
    }

    public double getRendementPourcent() {
        return rendementPourcent;
    }

    public void setRendementPourcent(double rendementPourcent) {
        this.rendementPourcent = rendementPourcent;
    }

    public Double getCapaciteReservoirLitres() {
        return capaciteReservoirLitres;
    }

    public void setCapaciteReservoirLitres(Double capaciteReservoirLitres) {
        this.capaciteReservoirLitres = capaciteReservoirLitres;
    }

    public Double getConsommationLitresHeure() {
        return consommationLitresHeure;
    }

    public void setConsommationLitresHeure(Double consommationLitresHeure) {
        this.consommationLitresHeure = consommationLitresHeure;
    }

    public double getPuissanceSourceKw() {
        return puissanceSourceKw;
    }

    public void setPuissanceSourceKw(double puissanceSourceKw) {
        this.puissanceSourceKw = puissanceSourceKw;
    }

    public Long getFoyerId() {
        return foyerId;
    }

    public void setFoyerId(Long foyerId) {
        this.foyerId = foyerId;
    }
}
