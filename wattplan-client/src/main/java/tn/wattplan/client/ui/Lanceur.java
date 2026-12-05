package tn.wattplan.client.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Lanceur de l'interface graphique.
 * Lancer avec :  mvn -pl wattplan-client exec:java
 * (ou clic droit > Run sur cette classe dans IntelliJ)
 */
public class Lanceur {

    public static void main(String[] args) {
        // Apparence système (plus lisible sous Windows)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {
            // on garde l'apparence par défaut de Java
        }
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale fenetre = new FenetrePrincipale();
            fenetre.setVisible(true);
        });
    }
}
