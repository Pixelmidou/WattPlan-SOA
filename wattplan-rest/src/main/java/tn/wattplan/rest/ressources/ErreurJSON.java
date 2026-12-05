package tn.wattplan.rest.ressources;

/**
 * Objet JSON renvoyé en cas d'erreur, par exemple :
 *   { "erreur": "Le foyer 99 n'existe pas." }
 * Il permet au client d'afficher un message clair au lieu d'une page HTML.
 */
public class ErreurJSON {

    private String erreur;

    public ErreurJSON() {
    }

    public ErreurJSON(String erreur) {
        this.erreur = erreur;
    }

    public String getErreur() {
        return erreur;
    }

    public void setErreur(String erreur) {
        this.erreur = erreur;
    }
}
