package tn.wattplan.commun;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.io.Serializable;

/**
 * Un foyer = une habitation qui utilise WattPlan.
 * C'est une entité JPA : Hibernate crée la table "foyer" dans la base SQLite
 * (les colonnes correspondent aux attributs ci-dessous).
 */
@Entity
@Table(name = "foyer")
public class Foyer implements Serializable {

    // Clé primaire générée automatiquement (1, 2, 3, ...)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nom;

    @Column(length = 80)
    private String ville;

    // Constructeur vide obligatoire pour JPA et pour la conversion JSON/SOAP
    public Foyer() {
    }

    public Foyer(String nom, String ville) {
        this.nom = nom;
        this.ville = ville;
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

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    /** Texte affiché dans les listes de l'interface (JList, JComboBox). */
    @Override
    public String toString() {
        if (ville == null || ville.isBlank()) {
            return nom;
        }
        return nom + " (" + ville + ")";
    }
}
