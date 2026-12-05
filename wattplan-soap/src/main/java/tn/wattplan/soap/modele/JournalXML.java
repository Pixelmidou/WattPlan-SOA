package tn.wattplan.soap.modele;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Une coupure déclarée, échangée dans les messages SOAP.
 * Les dates sont transmises en texte au format ISO :
 *   dateCoupure : "2026-11-20"   (année-mois-jour)
 *   heureDebut  : "14:30:00"     (heures:minutes:secondes)
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "journalXML")
public class JournalXML {

    private Long id;
    private String dateCoupure;
    private String heureDebut;
    private String quartier;
    private int dureeMinutes;
    private int reprisesDansJournee;
    private String commentaire;
    private long foyerId;

    public JournalXML() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDateCoupure() {
        return dateCoupure;
    }

    public void setDateCoupure(String dateCoupure) {
        this.dateCoupure = dateCoupure;
    }

    public String getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(String heureDebut) {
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

    public long getFoyerId() {
        return foyerId;
    }

    public void setFoyerId(long foyerId) {
        this.foyerId = foyerId;
    }
}
