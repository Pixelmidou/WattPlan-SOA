package tn.wattplan.commun;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;

/**
 * Un appareil électrique du foyer (réfrigérateur, ventilateur, pompe à eau...).
 *
 * La "priorite" indique l'importance de l'appareil pendant une coupure :
 *   1 = indispensable (fonctionne pendant la coupure)  -> P1
 *   2 = important (fonctionne seulement quand le courant revient) -> P2
 *   3 = confort (fonctionne seulement quand le courant revient)   -> P3
 *
 * L'énergie consommée est calculée ainsi :
 *   puissance (kW) = puissanceW * quantite / 1000
 *   énergie (kWh)  = puissance (kW) * nombre d'heures d'utilisation
 */
@Entity
@Table(name = "appareil")
public class Appareil implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    // Puissance d'un appareil en watts (ex : 150 pour un réfrigérateur)
    @Column(nullable = false)
    private double puissanceW;

    // Nombre d'appareils identiques (ex : 2 ventilateurs)
    @Column(nullable = false)
    private int quantite = 1;

    // Nombre d'heures d'utilisation par jour (entre 0 et 24)
    @Column(nullable = false)
    private double heuresParJour;

    // Priorité : 1, 2 ou 3 (voir explication en haut du fichier)
    @Column(nullable = false)
    private int priorite = 1;

    // Identifiant du foyer auquel appartient l'appareil (clé étrangère simple).
    // On garde un simple Long pour rester simple (pas de @ManyToOne).
    @Column(name = "foyer_id", nullable = false)
    private Long foyerId;

    public Appareil() {
    }

    public Appareil(String nom, double puissanceW, int quantite,
                    double heuresParJour, int priorite, Long foyerId) {
        this.nom = nom;
        this.puissanceW = puissanceW;
        this.quantite = quantite;
        this.heuresParJour = heuresParJour;
        this.priorite = priorite;
        this.foyerId = foyerId;
    }

    /** Puissance totale des appareils identiques, en kiloWatts (kW). */
    public double puissanceKw() {
        return puissanceW * quantite / 1000.0;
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

    public Long getFoyerId() {
        return foyerId;
    }

    public void setFoyerId(Long foyerId) {
        this.foyerId = foyerId;
    }
}
