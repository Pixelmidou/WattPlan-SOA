package tn.wattplan.client.ui;

import tn.wattplan.client.rest.ClientREST;
import tn.wattplan.commun.Appareil;
import tn.wattplan.commun.AppareilSimule;
import tn.wattplan.commun.DemandeSimulation;
import tn.wattplan.commun.Foyer;
import tn.wattplan.commun.JournalCoupure;
import tn.wattplan.commun.TypeSource;
import tn.wattplan.commun.ResultatSimulation;
import tn.wattplan.commun.SourceSecours;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ============================================================================
 * INTERFACE GRAPHIQUE WATTPLAN (Swing)
 * ============================================================================
 * Elle remplace la console et consomme les services web :
 *
 *   Onglet 1 "Foyers & appareils" : CRUD REST des foyers + appareils + source
 *   Onglet 2 "Simulation"         : POST /simulation (calcul + tableau des cycles)
 *   Onglet 3 "Test SOAP"          : appel du service SOAP via le proxy wsimport
 *   Onglet 4 "Journal coupures"   : CRUD REST du journal des coupures
 *   Onglet 5 "XML & XPath"        : validation XSD + requêtes XPath via REST
 *
 * Toutes les erreurs renvoyées par les services (400, 404, 409...) sont
 * affichées dans des boîtes de dialogue claires.
 */
public class FenetrePrincipale extends JFrame {

    private final ClientREST rest = new ClientREST();

    // ---------------- Onglet 1 : foyers / appareils ----------------
    private final DefaultListModel<Foyer> modeleFoyers = new DefaultListModel<>();
    private final JList<Foyer> listeFoyers = new JList<>(modeleFoyers);
    private final JTextField champNomFoyer = new JTextField(18);
    private final JTextField champVilleFoyer = new JTextField(18);

    private final DefaultTableModel modeleAppareils = new DefaultTableModel(
            new String[]{"Id", "Nom", "Puissance (W)", "Qté", "h/jour", "Priorité"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // tableau en lecture seule : on passe par les champs
        }
    };
    private final JTable tableAppareils = new JTable(modeleAppareils);

    private final JTextField champNomAppareil = new JTextField(14);
    private final JTextField champPuissance = new JTextField(6);
    private final JSpinner champQuantite = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final JTextField champHeures = new JTextField(5);
    private final JComboBox<String> champPriorite =
            new JComboBox<>(new String[]{"1 - indispensable", "2 - important", "3 - confort"});

    private final JComboBox<String> typeSource =
            new JComboBox<>(new String[]{"BATTERIE", "GROUPE", "AUCUNE"});
    private final JTextField sourceCapacite = new JTextField(6);
    private final JTextField sourceReserve = new JTextField(6);
    private final JTextField sourcePuissance = new JTextField(6);
    private final JTextField sourceRendement = new JTextField(6);
    private final JTextField sourceConso = new JTextField(6);
    private final JLabel libelleCapacite = new JLabel("Capacité max (kWh) :");
    private final JLabel libelleReserve = new JLabel("Réserve (kWh) :");
    private final JLabel libellePuissance = new JLabel("Chargeur (kW) :");
    private final JLabel libelleRendement = new JLabel("Rendement (%) :");
    private final JLabel libelleConso = new JLabel("Consommation (L/h) :");

    // ---------------- Onglet 2 : simulation ----------------
    private final JSpinner heuresCourant = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 24.0, 0.5));
    private final JSpinner heuresCoupure = new JSpinner(new SpinnerNumberModel(2.0, 0.5, 168.0, 0.5));
    private final JSpinner nombreCycles = new JSpinner(new SpinnerNumberModel(3, 1, 50, 1));
    private final JCheckBox utiliserBase = new JCheckBox(
            "Données du foyer (REST + base)", true);
    // Coché = calcul direct dans l'interface (dépannage).
    // Décoché = la simulation passe par le service REST POST /simulation.
    private final JCheckBox moteurLocal = new JCheckBox(
            "Calcul local (sans service web)", false);
    private final JSpinner demoFrigo = new JSpinner(new SpinnerNumberModel(1, 1, 3, 1));
    private final JTextArea zoneResultat = new JTextArea(16, 90);
    private final DefaultTableModel modeleCycles = new DefaultTableModel(
            new String[]{"Cycle", "Énergie coupure (kWh)", "Recharge (kWh)",
                    "Réserve restante", "Couverte ?", "Commentaire"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // ---------------- Onglet 3 : SOAP ----------------
    private final JTextArea zoneSOAP = new JTextArea(18, 90);

    // ---------------- Onglet 4 : journal ----------------
    private final DefaultTableModel modeleJournal = new DefaultTableModel(
            new String[]{"Id", "Date", "Heure", "Quartier", "Durée (min)", "Reprises", "Foyer"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tableJournal = new JTable(modeleJournal);
    private final JTextField journalDate = new JTextField("2026-12-01", 10);
    private final JTextField journalHeure = new JTextField("18:30", 6);
    private final JTextField journalQuartier = new JTextField("Sahloul", 12);
    private final JTextField journalDuree = new JTextField("120", 5);
    private final JTextField journalReprises = new JTextField("2", 4);
    private final JComboBox<Foyer> journalFoyer = new JComboBox<>() {
        // Largeur minimale pour que les noms de foyers soient lisibles
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            d.width = Math.max(170, d.width);
            return d;
        }
    };
    private final JCheckBox journalTousFoyers = new JCheckBox("Tous les foyers", true);

    // ---------------- Onglet 5 : XML / XPath ----------------
    private final JTextArea zoneXml = new JTextArea(14, 45);
    private final JTextArea zoneXPath = new JTextArea(14, 45);
    private final JTextField champRequeteXPath =
            new JTextField("//appareil[@priorite='1']/nom", 40);

    public FenetrePrincipale() {
        super("WattPlan — Simulateur de coupures d'électricité (LSI3, FSS)");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1180, 760);
        setLocationRelativeTo(null);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("1. Foyers & appareils", ongletFoyers());
        onglets.addTab("2. Simulation", ongletSimulation());
        onglets.addTab("3. Test SOAP", ongletSOAP());
        onglets.addTab("4. Journal des coupures", ongletJournal());
        onglets.addTab("5. XML & XPath", ongletXml());
        add(onglets);

        // Premier chargement depuis le service REST
        SwingUtilities.invokeLater(() -> {
            chargerFoyers();
            chargerJournal();
        });
    }

    // =====================================================================
    // ONGLET 1 : FOYERS ET APPAREILS
    // =====================================================================
    private JPanel ongletFoyers() {
        // --- Partie gauche : liste des foyers ---
        listeFoyers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeFoyers.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afficherDetailsFoyer();
            }
        });

        JPanel gauche = new JPanel(new BorderLayout(5, 5));
        gauche.setBorder(BorderFactory.createTitledBorder("Foyers"));
        gauche.add(new JScrollPane(listeFoyers), BorderLayout.CENTER);

        JPanel formFoyer = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(2, 2, 2, 2);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; formFoyer.add(new JLabel("Nom :"), g);
        g.gridx = 1; formFoyer.add(champNomFoyer, g);
        g.gridx = 0; g.gridy = 1; formFoyer.add(new JLabel("Ville :"), g);
        g.gridx = 1; formFoyer.add(champVilleFoyer, g);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton rafraichir = new JButton("Rafraîchir");
        boutons.add(ajouter);
        boutons.add(modifier);
        boutons.add(supprimer);
        boutons.add(rafraichir);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        formFoyer.add(boutons, g);

        gauche.add(formFoyer, BorderLayout.SOUTH);

        ajouter.addActionListener(e -> actionCreerFoyer());
        modifier.addActionListener(e -> actionModifierFoyer());
        supprimer.addActionListener(e -> actionSupprimerFoyer());
        rafraichir.addActionListener(e -> chargerFoyers());

        // --- Partie droite : appareils du foyer + source ---
        JPanel droite = new JPanel(new BorderLayout(5, 5));
        droite.setBorder(BorderFactory.createTitledBorder(
                "Appareils du foyer sélectionné"));

        JPanel formAppareil = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        formAppareil.add(new JLabel("Nom :"));
        formAppareil.add(champNomAppareil);
        formAppareil.add(new JLabel("Puissance (W) :"));
        formAppareil.add(champPuissance);
        formAppareil.add(new JLabel("Qté :"));
        formAppareil.add(champQuantite);
        formAppareil.add(new JLabel("h/jour :"));
        formAppareil.add(champHeures);
        formAppareil.add(new JLabel("Priorité :"));
        formAppareil.add(champPriorite);

        JPanel boutonsAppareil = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        JButton ajouterAppareil = new JButton("Ajouter l'appareil");
        JButton supprimerAppareil = new JButton("Supprimer l'appareil sélectionné");
        JButton vider = new JButton("Vider les champs");
        boutonsAppareil.add(ajouterAppareil);
        boutonsAppareil.add(supprimerAppareil);
        boutonsAppareil.add(vider);

        JPanel hautDroite = new JPanel();
        hautDroite.setLayout(new BoxLayout(hautDroite, BoxLayout.Y_AXIS));
        hautDroite.add(formAppareil);
        hautDroite.add(boutonsAppareil);

        // --- Source de secours ---
        JPanel panneauSource = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        panneauSource.setBorder(BorderFactory.createTitledBorder("Source de secours (sourceSecours)"));
        panneauSource.add(new JLabel("Type :"));
        panneauSource.add(typeSource);
        panneauSource.add(libelleCapacite);
        panneauSource.add(sourceCapacite);
        panneauSource.add(libelleReserve);
        panneauSource.add(sourceReserve);
        panneauSource.add(libellePuissance);
        panneauSource.add(sourcePuissance);
        panneauSource.add(libelleRendement);
        panneauSource.add(sourceRendement);
        panneauSource.add(libelleConso);
        panneauSource.add(sourceConso);
        JButton enregistrerSource = new JButton("Enregistrer la source");
        panneauSource.add(enregistrerSource);

        typeSource.addActionListener(e -> adapterChampsSource());

        JPanel basDroite = new JPanel();
        basDroite.setLayout(new BoxLayout(basDroite, BoxLayout.Y_AXIS));
        basDroite.add(panneauSource);
        basDroite.add(Box.createVerticalStrut(4));

        JPanel centreDroite = new JPanel(new BorderLayout(5, 5));
        centreDroite.add(new JScrollPane(tableAppareils), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, gauche, droite);
        split.setDividerLocation(330);

        droite.add(hautDroite, BorderLayout.NORTH);
        droite.add(centreDroite, BorderLayout.CENTER);
        droite.add(basDroite, BorderLayout.SOUTH);

        ajouterAppareil.addActionListener(e -> actionAjouterAppareil());
        supprimerAppareil.addActionListener(e -> actionSupprimerAppareil());
        vider.addActionListener(e -> {
            champNomAppareil.setText("");
            champPuissance.setText("");
            champHeures.setText("");
            champQuantite.setValue(1);
        });
        enregistrerSource.addActionListener(e -> actionEnregistrerSource());

        adapterChampsSource();

        JPanel panneau = new JPanel(new BorderLayout());
        panneau.add(split, BorderLayout.CENTER);
        return panneau;
    }

    /** Adapte les libellés des champs selon le type de source choisi. */
    private void adapterChampsSource() {
        String type = (String) typeSource.getSelectedItem();
        boolean batterie = "BATTERIE".equals(type);
        boolean groupe = "GROUPE".equals(type);
        boolean aucune = "AUCUNE".equals(type);

        libelleCapacite.setText(groupe ? "Réservoir (L) :" : "Capacité max (kWh) :");
        libelleReserve.setText(groupe ? "Niveau (%) :" : "Réserve (kWh) :");
        libellePuissance.setText(groupe ? "Groupe (kW) :" : "Chargeur (kW) :");

        libelleCapacite.setVisible(!aucune);
        sourceCapacite.setVisible(!aucune);
        libelleReserve.setVisible(!aucune);
        sourceReserve.setVisible(!aucune);
        libellePuissance.setVisible(!aucune);
        sourcePuissance.setVisible(!aucune);
        libelleRendement.setVisible(batterie);
        sourceRendement.setVisible(batterie);
        libelleConso.setVisible(groupe);
        sourceConso.setVisible(groupe);
    }

    // =====================================================================
    // ONGLET 2 : SIMULATION
    // =====================================================================
    private JPanel ongletSimulation() {
        JPanel parametres = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        parametres.add(new JLabel("Heures de courant :"));
        parametres.add(heuresCourant);
        parametres.add(new JLabel("Heures de coupure :"));
        parametres.add(heuresCoupure);
        parametres.add(new JLabel("Nombre de cycles :"));
        parametres.add(nombreCycles);
        parametres.add(utiliserBase);
        parametres.add(moteurLocal);

        JPanel options = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        options.add(new JLabel("(Démo locale) nombre de réfrigérateurs :"));
        options.add(demoFrigo);

        JButton lancer = new JButton("Lancer la simulation");
        JButton effacer = new JButton("Effacer");
        options.add(lancer);
        options.add(effacer);

        JPanel haut = new JPanel();
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(parametres);
        haut.add(options);

        zoneResultat.setEditable(false);
        zoneResultat.setLineWrap(true);
        zoneResultat.setWrapStyleWord(true);
        zoneResultat.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JTable tableauCycles = new JTable(modeleCycles);
        tableauCycles.getColumnModel().getColumn(5).setPreferredWidth(330);
        JScrollPane scrollCycles = new JScrollPane(tableauCycles);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(zoneResultat), scrollCycles);
        split.setDividerLocation(300);

        lancer.addActionListener(e -> actionSimuler());
        effacer.addActionListener(e -> {
            zoneResultat.setText("");
            modeleCycles.setRowCount(0);
        });

        JPanel panneau = new JPanel(new BorderLayout(5, 5));
        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(split, BorderLayout.CENTER);

        JLabel note = new JLabel(" Estimations théoriques uniquement : WattPlan ne prédit pas les coupures "
                + "et ne garantit pas la sécurité d'une installation.");
        note.setForeground(new java.awt.Color(150, 60, 0));
        panneau.add(note, BorderLayout.SOUTH);
        return panneau;
    }

    // =====================================================================
    // ONGLET 3 : TEST SOAP
    // =====================================================================
    private JPanel ongletSOAP() {
        JPanel panneau = new JPanel(new BorderLayout(5, 5));

        JLabel info = new JLabel(
                "Appel du service SOAP http://localhost:8686/wattplan via le proxy généré par wsimport.");
        JButton appeler = new JButton("Appeler le service SOAP (simuler)");
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        haut.add(info);
        haut.add(appeler);

        zoneSOAP.setEditable(false);
        zoneSOAP.setLineWrap(true);
        zoneSOAP.setWrapStyleWord(true);
        zoneSOAP.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        appeler.addActionListener(e -> actionAppelerSOAP());

        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(new JScrollPane(zoneSOAP), BorderLayout.CENTER);
        return panneau;
    }

    private void actionAppelerSOAP() {
        Foyer foyer = listeFoyers.getSelectedValue();
        try {
            List<String[]> appareils = new ArrayList<>();
            String nom = "Foyer de démonstration";
            String type = "BATTERIE";
            double reserve = 4.2;
            double capacite = 5.0;
            double puissance = 1.2;

            if (foyer != null) {
                // On récupère les appareils du foyer sélectionné (via REST)
                List<Appareil> liste = rest.listerAppareils(foyer.getId());
                for (Appareil a : liste) {
                    appareils.add(new String[]{a.getNom(),
                            String.valueOf(a.getPuissanceW()),
                            String.valueOf(a.getQuantite()),
                            String.valueOf(a.getPriorite())});
                }
                SourceSecours s = rest.obtenirSource(foyer.getId());
                if (s != null) {
                    type = s.getType().name();
                    if (s.getType() == TypeSource.BATTERIE) {
                        reserve = s.getReserveActuelle();
                        capacite = s.getReserveMaxKwh();
                        puissance = s.getPuissanceSourceKw();
                    } else if (s.getType() == TypeSource.GROUPE) {
                        // Pour rester simple, on envoie le niveau du réservoir en kW
                        // équivalent : le proxy SOAP ne traite que le cas batterie.
                        type = "GROUPE";
                        reserve = 0;
                        capacite = 0;
                        puissance = s.getPuissanceSourceKw();
                    }
                }
                nom = foyer.getNom();
            } else {
                // Aucun foyer sélectionné : scénario de démonstration
                appareils.add(new String[]{"Réfrigérateur", "150", "1", "1"});
                appareils.add(new String[]{"Éclairage LED", "10", "6", "1"});
            }
            if (appareils.isEmpty()) {
                throw new IllegalStateException("Le foyer sélectionné n'a aucun appareil.");
            }

            zoneSOAP.setText("Appel en cours...\n");

            // ClientSOAP utilise les classes générées par wsimport.
            // On passe par la réflexion pour que l'interface fonctionne aussi
            // quand le proxy SOAP n'a pas encore été généré (message explicite).
            Object client = Class.forName("tn.wattplan.client.soap.generated.ClientSOAP")
                    .getDeclaredConstructor().newInstance();
            String texte = (String) client.getClass()
                    .getMethod("simuler", String.class, double.class, double.class,
                            int.class, String.class, double.class, double.class,
                            double.class, List.class)
                    .invoke(client, nom,
                            (Double) heuresCourant.getValue(),
                            (Double) heuresCoupure.getValue(),
                            (Integer) nombreCycles.getValue(),
                            type, reserve, capacite, puissance, appareils);
            zoneSOAP.setText(texte);
        } catch (Throwable ex) {
            // L'interface Swing est aussi compilée sans les classes générées :
            // dans ce cas on explique clairement la commande à exécuter.
            String message = explication(ex);
            zoneSOAP.setText("Erreur SOAP : " + message + "\n\n"
                    + "Rappel :\n"
                    + "  1. lancez le serveur SOAP :  mvn -pl wattplan-soap exec:java\n"
                    + "  2. générez le proxy :         mvn -pl wattplan-client -Pclient-soap generate-sources\n"
                    + "  3. relancez l'interface avec les classes générées.\n");
        }
    }

    private String explication(Throwable ex) {
        if (ex instanceof NoClassDefFoundError || ex instanceof ClassNotFoundException) {
            return "les classes du proxy SOAP ne sont pas générées (wsimport). "
                    + "Exécutez : mvn -pl wattplan-client -Pclient-soap generate-sources "
                    + "après avoir démarré le serveur SOAP.";
        }
        return ex.getMessage() == null ? ex.toString() : ex.getMessage();
    }

    // =====================================================================
    // ONGLET 4 : JOURNAL DES COUPURES
    // =====================================================================
    private JPanel ongletJournal() {
        JPanel panneau = new JPanel(new BorderLayout(5, 5));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        form.add(new JLabel("Date (AAAA-MM-JJ) :"));
        form.add(journalDate);
        form.add(new JLabel("Heure (HH:MM) :"));
        form.add(journalHeure);
        form.add(new JLabel("Quartier :"));
        form.add(journalQuartier);
        form.add(new JLabel("Durée (min) :"));
        form.add(journalDuree);
        form.add(new JLabel("Reprises :"));
        form.add(journalReprises);
        form.add(new JLabel("Foyer :"));
        form.add(journalTousFoyers);
        form.add(journalFoyer);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        JButton ajouter = new JButton("Déclarer la coupure");
        JButton modifier = new JButton("Modifier la coupure sélectionnée");
        JButton supprimer = new JButton("Supprimer la coupure sélectionnée");
        JButton rafraichir = new JButton("Rafraîchir");
        boutons.add(ajouter);
        boutons.add(modifier);
        boutons.add(supprimer);
        boutons.add(rafraichir);

        JPanel haut = new JPanel();
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(form);
        haut.add(boutons);

        tableJournal.getSelectionModel().addListSelectionListener(e -> {
            int ligne = tableJournal.getSelectedRow();
            if (ligne >= 0) {
                journalDate.setText(String.valueOf(modeleJournal.getValueAt(ligne, 1)));
                journalHeure.setText(String.valueOf(modeleJournal.getValueAt(ligne, 2)));
                journalQuartier.setText(String.valueOf(modeleJournal.getValueAt(ligne, 3)));
                journalDuree.setText(String.valueOf(modeleJournal.getValueAt(ligne, 4)));
                journalReprises.setText(String.valueOf(modeleJournal.getValueAt(ligne, 5)));
            }
        });

        ajouter.addActionListener(e -> actionAjouterCoupure());
        modifier.addActionListener(e -> actionModifierCoupure());
        supprimer.addActionListener(e -> actionSupprimerCoupure());
        rafraichir.addActionListener(e -> chargerJournal());

        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(new JScrollPane(tableJournal), BorderLayout.CENTER);
        return panneau;
    }

    // =====================================================================
    // ONGLET 5 : XML & XPATH
    // =====================================================================
    private JPanel ongletXml() {
        JPanel panneau = new JPanel(new BorderLayout(5, 5));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton etat = new JButton("Valider le XML avec le XSD (GET /xml/etat)");
        haut.add(etat);
        haut.add(new JLabel("Requête XPath :"));
        haut.add(champRequeteXPath);
        JButton executer = new JButton("Exécuter");
        haut.add(executer);

        // Deux zones séparées : le résultat de la validation ne doit pas
        // effacer le résultat de la requête XPath (et inversement).
        zoneXml.setEditable(false);
        zoneXml.setLineWrap(true);
        zoneXml.setWrapStyleWord(true);
        zoneXml.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        zoneXPath.setEditable(false);
        zoneXPath.setLineWrap(true);
        zoneXPath.setWrapStyleWord(true);
        zoneXPath.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        JPanel titres = new JPanel(new GridLayout(1, 2, 6, 0));
        titres.add(new JLabel("1) État de la validation du document (XSD)"));
        titres.add(new JLabel("2) Résultat de la requête XPath (JSON du service)"));
        titres.setBorder(new EmptyBorder(4, 2, 2, 2));

        JPanel zones = new JPanel(new GridLayout(1, 2, 6, 0));
        zones.add(new JScrollPane(zoneXml));
        zones.add(new JScrollPane(zoneXPath));

        etat.addActionListener(e -> {
            try {
                zoneXml.setText(rest.etatXml());
            } catch (RuntimeException ex) {
                zoneXml.setText("Erreur : " + ex.getMessage());
            }
        });

        Runnable executerXPath = () -> {
            try {
                zoneXPath.setText(rest.executerXPath(champRequeteXPath.getText()));
            } catch (RuntimeException ex) {
                zoneXPath.setText("Erreur : " + ex.getMessage());
            }
        };
        executer.addActionListener(e -> executerXPath.run());
        champRequeteXPath.addActionListener(e -> executerXPath.run());

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(titres, BorderLayout.NORTH);
        centre.add(zones, BorderLayout.CENTER);

        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(centre, BorderLayout.CENTER);
        return panneau;
    }

    // =====================================================================
    // ACTIONS : FOYERS
    // =====================================================================

    private void chargerFoyers() {
        try {
            List<Foyer> foyers = rest.listerFoyers();
            modeleFoyers.clear();
            journalFoyer.removeAllItems();
            for (Foyer f : foyers) {
                modeleFoyers.addElement(f);
                journalFoyer.addItem(f);
            }
            if (!modeleFoyers.isEmpty()) {
                listeFoyers.setSelectedIndex(0);
            }
        } catch (RuntimeException ex) {
            afficherErreur("Chargement des foyers", ex);
        }
    }

    private void afficherDetailsFoyer() {
        Foyer foyer = listeFoyers.getSelectedValue();
        modeleAppareils.setRowCount(0);
        if (foyer == null) {
            return;
        }
        champNomFoyer.setText(foyer.getNom());
        champVilleFoyer.setText(foyer.getVille());

        try {
            for (Appareil a : rest.listerAppareils(foyer.getId())) {
                modeleAppareils.addRow(new Object[]{a.getId(), a.getNom(), a.getPuissanceW(),
                        a.getQuantite(), a.getHeuresParJour(), a.getPriorite()});
            }
            SourceSecours s = rest.obtenirSource(foyer.getId());
            if (s != null) {
                typeSource.setSelectedItem(s.getType().name());
                if (s.getType() == TypeSource.BATTERIE) {
                    sourceCapacite.setText(String.valueOf(s.getReserveMaxKwh()));
                    sourceReserve.setText(String.valueOf(s.getReserveActuelle()));
                    sourcePuissance.setText(String.valueOf(s.getPuissanceSourceKw()));
                    sourceRendement.setText(String.valueOf(s.getRendementPourcent()));
                } else if (s.getType() == TypeSource.GROUPE) {
                    sourceCapacite.setText(s.getCapaciteReservoirLitres() == null ? ""
                            : String.valueOf(s.getCapaciteReservoirLitres()));
                    sourceReserve.setText(String.valueOf(s.getReserveActuelle()));
                    sourcePuissance.setText(String.valueOf(s.getPuissanceSourceKw()));
                    sourceConso.setText(s.getConsommationLitresHeure() == null ? ""
                            : String.valueOf(s.getConsommationLitresHeure()));
                }
            } else {
                typeSource.setSelectedItem("AUCUNE");
            }
            adapterChampsSource();
        } catch (RuntimeException ex) {
            afficherErreur("Chargement des appareils", ex);
        }
    }

    private void actionCreerFoyer() {
        try {
            Foyer foyer = new Foyer(champNomFoyer.getText(), champVilleFoyer.getText());
            rest.creerFoyer(foyer);
            chargerFoyers();
        } catch (RuntimeException ex) {
            afficherErreur("Création du foyer", ex);
        }
    }

    private void actionModifierFoyer() {
        Foyer foyer = listeFoyers.getSelectedValue();
        if (foyer == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un foyer.");
            return;
        }
        try {
            foyer.setNom(champNomFoyer.getText());
            foyer.setVille(champVilleFoyer.getText());
            rest.modifierFoyer(foyer.getId(), foyer);
            chargerFoyers();
        } catch (RuntimeException ex) {
            afficherErreur("Modification du foyer", ex);
        }
    }

    private void actionSupprimerFoyer() {
        Foyer foyer = listeFoyers.getSelectedValue();
        if (foyer == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un foyer.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(this,
                "Supprimer le foyer \"" + foyer.getNom() + "\" ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            rest.supprimerFoyer(foyer.getId());
            chargerFoyers();
        } catch (RuntimeException ex) {
            afficherErreur("Suppression du foyer", ex);
        }
    }

    // =====================================================================
    // ACTIONS : APPAREILS ET SOURCE
    // =====================================================================

    private void actionAjouterAppareil() {
        Foyer foyer = listeFoyers.getSelectedValue();
        if (foyer == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un foyer.");
            return;
        }
        try {
            Appareil appareil = new Appareil(
                    champNomAppareil.getText(),
                    Double.parseDouble(champPuissance.getText().replace(',', '.')),
                    (Integer) champQuantite.getValue(),
                    Double.parseDouble(champHeures.getText().replace(',', '.')),
                    champPriorite.getSelectedIndex() + 1,
                    foyer.getId());
            rest.creerAppareil(appareil);
            afficherDetailsFoyer();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "La puissance et les heures doivent être des nombres.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            afficherErreur("Ajout de l'appareil", ex);
        }
    }

    private void actionSupprimerAppareil() {
        int ligne = tableAppareils.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un appareil dans le tableau.");
            return;
        }
        long id = Long.parseLong(String.valueOf(modeleAppareils.getValueAt(ligne, 0)));
        try {
            rest.supprimerAppareil(id);
            afficherDetailsFoyer();
        } catch (RuntimeException ex) {
            afficherErreur("Suppression de l'appareil", ex);
        }
    }

    private void actionEnregistrerSource() {
        Foyer foyer = listeFoyers.getSelectedValue();
        if (foyer == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un foyer.");
            return;
        }
        try {
            SourceSecours source = new SourceSecours();
            source.setFoyerId(foyer.getId());
            source.setType(TypeSource.valueOf((String) typeSource.getSelectedItem()));

            if (source.getType() == TypeSource.BATTERIE) {
                source.setReserveMaxKwh(nombre(sourceCapacite));
                source.setReserveActuelle(nombre(sourceReserve));
                source.setPuissanceSourceKw(nombre(sourcePuissance));
                source.setRendementPourcent(nombre(sourceRendement));
            } else if (source.getType() == TypeSource.GROUPE) {
                source.setCapaciteReservoirLitres(nombre(sourceCapacite));
                source.setReserveActuelle(nombre(sourceReserve));
                source.setPuissanceSourceKw(nombre(sourcePuissance));
                source.setConsommationLitresHeure(nombre(sourceConso));
            }

            if (rest.obtenirSource(foyer.getId()) == null) {
                rest.creerSource(source);
            } else {
                rest.modifierSource(foyer.getId(), source);
            }
            afficherDetailsFoyer();
            JOptionPane.showMessageDialog(this, "Source de secours enregistrée.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Les valeurs de la source doivent être des nombres.",
                    "Saisie invalide", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            afficherErreur("Enregistrement de la source", ex);
        }
    }

    private double nombre(JTextField champ) {
        return Double.parseDouble(champ.getText().trim().replace(',', '.'));
    }

    // =====================================================================
    // ACTIONS : SIMULATION
    // =====================================================================

    private void actionSimuler() {
        modeleCycles.setRowCount(0);
        try {
            Foyer foyer = listeFoyers.getSelectedValue();
            DemandeSimulation demande = new DemandeSimulation();
            demande.setHeuresCourant((Double) heuresCourant.getValue());
            demande.setHeuresCoupure((Double) heuresCoupure.getValue());
            demande.setNombreCycles((Integer) nombreCycles.getValue());

            if (utiliserBase.isSelected() && foyer != null) {
                // ---- Les données viennent de la base via REST ----
                demande.setNomFoyer(foyer.getNom());
                List<Appareil> appareilsBase = rest.listerAppareils(foyer.getId());
                if (appareilsBase.isEmpty()) {
                    throw new IllegalStateException("Ce foyer n'a aucun appareil : ajoutez-en d'abord.");
                }
                List<AppareilSimule> simules = new ArrayList<>();
                for (Appareil a : appareilsBase) {
                    simules.add(new AppareilSimule(a.getNom(), a.getPuissanceW(),
                            a.getQuantite(), a.getPriorite()));
                }
                demande.setAppareils(simules.toArray(new AppareilSimule[0]));

                SourceSecours s = rest.obtenirSource(foyer.getId());
                if (s != null) {
                    demande.setTypeSource(s.getType());
                    if (s.getType() == TypeSource.BATTERIE) {
                        demande.setCapaciteMax(s.getReserveMaxKwh());
                        demande.setReserveDepart(s.getReserveActuelle());
                        demande.setPuissanceSourceKw(s.getPuissanceSourceKw());
                        demande.setRendementPourcent(s.getRendementPourcent());
                    } else if (s.getType() == TypeSource.GROUPE) {
                        demande.setCapaciteMax(s.getCapaciteReservoirLitres() == null ? 0
                                : s.getCapaciteReservoirLitres());
                        demande.setReserveDepart(s.getReserveActuelle());
                        demande.setPuissanceSourceKw(s.getPuissanceSourceKw());
                        demande.setConsommationLitresHeure(
                                s.getConsommationLitresHeure() == null ? 0
                                        : s.getConsommationLitresHeure());
                    }
                }
            } else {
                // ---- Scénario de démonstration (aucune base requise) ----
                demande.setNomFoyer("Démonstration locale");
                demande.setTypeSource(TypeSource.BATTERIE);
                demande.setCapaciteMax(5.0);
                demande.setReserveDepart(4.2);
                demande.setPuissanceSourceKw(1.2);
                demande.setRendementPourcent(92);
                int nbFrigos = (Integer) demoFrigo.getValue();
                demande.setAppareils(new AppareilSimule[]{
                        new AppareilSimule("Réfrigérateur", 150, nbFrigos, 1),
                        new AppareilSimule("Éclairage LED", 10, 6, 1),
                        new AppareilSimule("Ventilateur", 45, 2, 2)
                });
            }

            ResultatSimulation resultat;
            String origine;
            if (moteurLocal.isSelected()) {
                // Calcul direct : utile si les services ne sont pas démarrés
                resultat = new tn.wattplan.commun.SimulationMoteur().simuler(demande);
                origine = "calcul local (sans service web)";
            } else {
                resultat = rest.simuler(demande);
                origine = "service REST (POST /simulation)";
            }

            zoneResultat.setText(texteResultat(resultat, origine));
            if (resultat.getCycles() != null) {
                for (tn.wattplan.commun.CycleResultat c : resultat.getCycles()) {
                    modeleCycles.addRow(new Object[]{
                            c.getNumero(),
                            c.getEnergieCoupureKwh(),
                            c.getEnergieRechargeeKwh(),
                            c.getReserveRestante(),
                            c.isCouverte() ? "oui" : "NON",
                            c.getCommentaire()});
                }
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(), "Simulation impossible", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String texteResultat(ResultatSimulation r, String origine) {
        StringBuilder t = new StringBuilder();
        t.append("Foyer            : ").append(r.getNomFoyer()).append("\n");
        t.append("Statut           : ").append(r.getStatut()).append("\n");
        t.append("Origine du calcul: ").append(origine).append("\n");
        t.append("----------------------------------------------------------\n");
        t.append("Puissance totale      : ").append(r.getPuissanceTotaleKw()).append(" kW\n");
        t.append("Énergie P1/coupure    : ").append(r.getEnergieP1ParCoupureKwh()).append(" kWh\n");
        t.append("Recharge requise      : ").append(r.getEnergieRechargeRequiseKwh()).append(" kWh\n");
        t.append("Recharge fournie      : ").append(r.getEnergieFournieParRepriseKwh()).append(" kWh\n");
        t.append("Énergie totale coupures: ").append(r.getEnergieTotaleCoupuresKwh()).append(" kWh\n");
        t.append("Réserve finale        : ").append(r.getReserveFinale())
                .append(" (-1 = aucune source)\n");
        t.append("Cycles simulés        : ").append(r.getCyclesSimules()).append("\n");
        if (r.getAlertePuissance() != null) {
            t.append("ALERTE : ").append(r.getAlertePuissance()).append("\n");
        }
        t.append("----------------------------------------------------------\n");
        t.append(r.getMessage()).append("\n");
        t.append("\nRappel : estimations théoriques, l'application ne prédit pas les coupures.\n");
        return t.toString();
    }

    // =====================================================================
    // ACTIONS : JOURNAL
    // =====================================================================

    private void chargerJournal() {
        try {
            modeleJournal.setRowCount(0);
            Long filtre = null;
            Foyer foyer = (Foyer) journalFoyer.getSelectedItem();
            if (!journalTousFoyers.isSelected() && foyer != null) {
                filtre = foyer.getId();
            }
            for (JournalCoupure c : rest.listerJournal(filtre)) {
                modeleJournal.addRow(new Object[]{c.getId(), c.getDateCoupure(),
                        c.getHeureDebut(), c.getQuartier(), c.getDureeMinutes(),
                        c.getReprisesDansJournee(), c.getFoyerId()});
            }
        } catch (RuntimeException ex) {
            afficherErreur("Chargement du journal", ex);
        }
    }

    private JournalCoupure lireFormulaireJournal() {
        Foyer foyer = (Foyer) journalFoyer.getSelectedItem();
        if (foyer == null) {
            throw new IllegalStateException("Sélectionnez un foyer.");
        }
        JournalCoupure c = new JournalCoupure();
        c.setDateCoupure(LocalDate.parse(journalDate.getText().trim()));
        String heure = journalHeure.getText().trim();
        if (heure.length() == 5) {
            heure = heure + ":00"; // le format attendu est HH:MM:SS
        }
        c.setHeureDebut(LocalTime.parse(heure));
        c.setQuartier(journalQuartier.getText().trim());
        c.setDureeMinutes(Integer.parseInt(journalDuree.getText().trim()));
        c.setReprisesDansJournee(Integer.parseInt(journalReprises.getText().trim()));
        c.setFoyerId(foyer.getId());
        return c;
    }

    private void actionAjouterCoupure() {
        try {
            rest.creerCoupure(lireFormulaireJournal());
            chargerJournal();
        } catch (RuntimeException ex) {
            afficherErreur("Déclaration de la coupure", ex);
        }
    }

    private void actionModifierCoupure() {
        int ligne = tableJournal.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une coupure.");
            return;
        }
        try {
            long id = Long.parseLong(String.valueOf(modeleJournal.getValueAt(ligne, 0)));
            rest.modifierCoupure(id, lireFormulaireJournal());
            chargerJournal();
        } catch (RuntimeException ex) {
            afficherErreur("Modification de la coupure", ex);
        }
    }

    private void actionSupprimerCoupure() {
        int ligne = tableJournal.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord une coupure.");
            return;
        }
        long id = Long.parseLong(String.valueOf(modeleJournal.getValueAt(ligne, 0)));
        try {
            rest.supprimerCoupure(id);
            chargerJournal();
        } catch (RuntimeException ex) {
            afficherErreur("Suppression de la coupure", ex);
        }
    }

    // =====================================================================
    // OUTILS
    // =====================================================================

    private void afficherErreur(String action, Exception ex) {
        String message = ex.getMessage() == null ? ex.toString() : ex.getMessage();
        // Erreur de connexion : le service REST n'est sans doute pas démarré
        if (message.contains("ConnectException") || message.contains("Connection refused")
                || ex.getCause() instanceof java.net.ConnectException) {
            message = "Impossible de joindre le service REST sur " + ClientREST.BASE
                    + "\nVérifiez que Tomcat est lancé et que le fichier wattplan-rest.war est déployé.";
        }
        JOptionPane.showMessageDialog(this, message, action, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
    }
}
