package tn.wattplan.commun;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Une coupure d'électricité déclarée par le foyer (journal des coupures).
 * Exemple : le 2026-11-20 à 14:30, quartier Sahloul, coupure de 120 minutes,
 * avec 2 reprises du courant dans la journée.
 */
@Entity
@Table(name = "journal_coupure")
public class JournalCoupure implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dateCoupure;

    @Column(nullable = false)
    private LocalTime heureDebut;

    @Column(nullable = false, length = 80)
    private String quartier;

    // Durée totale de la coupure, en minutes
    @Column(nullable = false)
    private int dureeMinutes;

    // Nombre de fois où le courant est revenu pendant la journée (0, 1, 2, ...)
    @Column(nullable = false)
    private int reprisesDansJournee;

    @Column(length = 255)
    private String commentaire;

    @Column(name = "foyer_id", nullable = false)
    private Long foyerId;

    public JournalCoupure() {
    }

    public JournalCoupure(LocalDate dateCoupure, LocalTime heureDebut, String quartier,
                          int dureeMinutes, int reprisesDansJournee,
                          String commentaire, Long foyerId) {
        this.dateCoupure = dateCoupure;
        this.heureDebut = heureDebut;
        this.quartier = quartier;
        this.dureeMinutes = dureeMinutes;
        this.reprisesDansJournee = reprisesDansJournee;
        this.commentaire = commentaire;
        this.foyerId = foyerId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDateCoupure() {
        return dateCoupure;
    }

    public void setDateCoupure(LocalDate dateCoupure) {
        this.dateCoupure = dateCoupure;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public String getQuartier() {
        return quartier;
    }

    public void setQuartier(String quartier) {
        this.quartier = quartier;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }

    public int getReprisesDansJournee() {
        return reprisesDansJournee;
    }

    public void setReprisesDansJournee(int reprisesDansJournee) {
        this.reprisesDansJournee = reprisesDansJournee;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Long getFoyerId() {
        return foyerId;
    }

    public void setFoyerId(Long foyerId) {
        this.foyerId = foyerId;
    }

    /** Texte affiché dans les listes de l'interface. */
    @Override
    public String toString() {
        return dateCoupure + " " + heureDebut + " - " + quartier
                + " (" + dureeMinutes + " min)";
    }
}
