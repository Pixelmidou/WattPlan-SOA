package tn.wattplan.commun;

/**
 * Type de moyen de secours d'un foyer.
 *
 * <ul>
 *   <li>{@link #BATTERIE} — batterie ou onduleur : la réserve se compte en kWh.</li>
 *   <li>{@link #GROUPE} — groupe électrogène : la réserve se compte en litres de carburant.</li>
 *   <li>{@link #AUCUNE} — aucun secours : pendant une coupure, rien ne fonctionne.</li>
 * </ul>
 *
 * Ces trois valeurs servent de vocabulaire commun : elles s'écrivent telles quelles
 * dans le document XML, dans le message SOAP et dans le JSON REST.
 */
public enum TypeSource {
    BATTERIE,
    GROUPE,
    AUCUNE
}
