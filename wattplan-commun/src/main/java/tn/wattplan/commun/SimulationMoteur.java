package tn.wattplan.commun;

/**
 * <h2>Moteur de calcul de WattPlan — toute la logique métier</h2>
 *
 * Cette classe ne connaît ni SOAP, ni REST, ni la base de données : elle reçoit
 * une {@link DemandeSimulation} et renvoie un {@link ResultatSimulation}.
 * C'est volontaire : le même calcul sert au service SOAP, au service REST et au
 * mode « calcul local » de l'interface, et il est testé une seule fois
 * ({@code SimulationMoteurTest}, 9 tests).
 *
 * <h3>La seule formule utilisée</h3>
 * <pre>énergie (kWh) = puissance (kW) × durée (h)</pre>
 *
 * <h3>Les trois priorités d'appareils</h3>
 * <ul>
 *   <li><b>P1 – indispensable</b> : fonctionne <i>pendant</i> la coupure
 *       (réfrigérateur, éclairage). C'est lui qui vide la réserve.</li>
 *   <li><b>P2 – important</b> et <b>P3 – confort</b> : ne fonctionnent que
 *       lorsque le courant est revenu. Ils demandent donc de l'énergie de
 *       <i>recharge</i> pendant la reprise.</li>
 * </ul>
 *
 * <h3>Un cycle complet</h3>
 * <ol>
 *   <li><b>Coupure</b> : la réserve perd {@code puissance P1 × heures de coupure}.</li>
 *   <li><b>Reprise du courant</b> : la réserve se recharge de
 *       {@code min( (P1+P2) × heures de courant , puissance de la source × heures de courant × rendement )}
 *       sans jamais dépasser la capacité maximale (le surplus est perdu).</li>
 * </ol>
 *
 * <h3>Trois comportements selon la source de secours</h3>
 * <ul>
 *   <li><b>BATTERIE</b> : réserve en kWh, décrémentée puis rechargée à chaque cycle.</li>
 *   <li><b>GROUPE</b> : réserve en litres ; les litres consommés sont proportionnels
 *       à l'énergie fournie ({@code litres = énergie / puissance du groupe × consommation}).</li>
 *   <li><b>AUCUNE</b> : aucune énergie n'est fournie ; on renvoie l'énergie
 *       <i>demandée</i> et le statut INCOMPLET, jamais un chiffre inventé.</li>
 * </ul>
 *
 * <h3>Règle d'honnêteté du calcul</h3>
 * Si la réserve ne couvre pas une coupure, la simulation <b>s'arrête à ce cycle</b>
 * et le statut devient <b>INCOMPLET</b>, avec un message qui propose des pistes.
 */
public class SimulationMoteur {

    /**
     * Point d'entrée n°1 : simuler UN foyer.
     * Renvoie un objet ResultatSimulation complet.
     * Lève IllegalArgumentException si les paramètres sont invalides
     * (les services REST/SOAP vérifient avant d'appeler le moteur).
     */
    public ResultatSimulation simuler(DemandeSimulation d) {
        String erreur = verifier(d);
        if (erreur != null) {
            throw new IllegalArgumentException(erreur);
        }

        // ---- 1. Bilan de puissance des appareils ----
        double puissanceP1 = puissanceParPriorite(d.getAppareils(), 1); // kW
        double puissanceP2 = puissanceParPriorite(d.getAppareils(), 2);
        double puissanceP3 = puissanceParPriorite(d.getAppareils(), 3);

        double puissanceTotale = puissanceP1 + puissanceP2 + puissanceP3;

        // Énergie demandée pendant UNE coupure (seuls les appareils P1 tournent)
        double energieP1 = puissanceP1 * d.getHeuresCoupure();

        // Énergie "de recharge" demandée pendant UNE reprise du courant :
        // les appareils P1 et P2 doivent refaire le plein pendant les heures de courant.
        double energieRechargeRequise = (puissanceP1 + puissanceP2) * d.getHeuresCourant();

        // On normalise le type de source avant tout calcul : une demande reçue
        // sans source (champ absent du JSON) est traitée comme AUCUNE.
        if (d.getTypeSource() == null) {
            d.setTypeSource(TypeSource.AUCUNE);
        }

        ResultatSimulation r = new ResultatSimulation();
        r.setNomFoyer(d.getNomFoyer());
        r.setPuissanceTotaleKw(arrondi(puissanceTotale));
        r.setEnergieP1ParCoupureKwh(arrondi(energieP1));
        r.setPuissanceP1P2Kw(arrondi(puissanceP1 + puissanceP2));
        r.setEnergieRechargeRequiseKwh(arrondi(energieRechargeRequise));

        if (d.getTypeSource() == TypeSource.AUCUNE) {
            // ---- 2a. Aucun moyen de secours : on ne calcule pas d'énergie fournie ----
            r.setEnergieFournieParRepriseKwh(0);
            r.setEnergieTotaleCoupuresKwh(0);   // énergie réellement fournie : aucune
            r.setReserveFinale(-1);             // -1 = « pas de réserve » (convention affichée)
            r.setToutesCoupuresCouvertes(false);
            remplitCyclesSansSource(r, d, energieP1);
            r.setStatut("INCOMPLET");
            r.setMessage("Aucune source de secours : pendant chaque coupure, les appareils "
                    + "restent éteints. Énergie demandée par les appareils P1 : "
                    + arrondi(energieP1) + " kWh par coupure (non fournie).");
            return r;
        }

        // ---- 2b. Énergie que la source peut remettre en réserve pendant UNE reprise ----
        //     = min( énergie demandée par P1+P2 , puissance de la source x heures de courant )
        //       (le rendement ne concerne que la batterie)
        double rendement = 1.0;
        if (d.getTypeSource() == TypeSource.BATTERIE) {
            rendement = d.getRendementPourcent() / 100.0;
        }
        double capaciteRemplissage = d.getPuissanceSourceKw() * d.getHeuresCourant() * rendement;
        double energieFournie = Math.min(energieRechargeRequise, capaciteRemplissage);
        r.setEnergieFournieParRepriseKwh(arrondi(energieFournie));

        // ---- 3. Alerte de puissance (on ne fournit pas plus que la puissance nominale) ----
        if (puissanceP1 > d.getPuissanceSourceKw()) {
            r.setAlertePuissance("La source (" + arrondi(d.getPuissanceSourceKw())
                    + " kW) est moins puissante que les appareils P1 (" + arrondi(puissanceP1)
                    + " kW) : ils ne pourront pas tous fonctionner en même temps.");
        }

        // ---- 4. Boucle sur les cycles ----
        if (d.getTypeSource() == TypeSource.BATTERIE) {
            simuleBatterie(r, d, energieP1, energieFournie);
        } else {
            simuleGroupe(r, d, energieP1, energieFournie);
        }
        return r;
    }

    /**
     * Point d'entrée n°2 : comparer plusieurs foyers (même scénario de coupures,
     * même source de secours, mais des appareils différents).
     * Le tableau "noms" et le tableau "appareilsParFoyer" ont la même taille.
     */
    public ResultatSimulation simulerFoyers(String[] noms, AppareilSimule[][] appareilsParFoyer,
                                            DemandeSimulation source) {
        if (noms == null || appareilsParFoyer == null || noms.length != appareilsParFoyer.length) {
            throw new IllegalArgumentException("La comparaison doit fournir un nom et une liste "
                    + "d'appareils pour chaque foyer.");
        }

        ResultatSimulation global = new ResultatSimulation();
        BilanFoyer[] bilans = new BilanFoyer[noms.length];
        boolean toutOk = true;

        for (int i = 0; i < noms.length; i++) {
            // On construit une demande pour CE foyer à partir du scénario commun
            DemandeSimulation demande = new DemandeSimulation();
            demande.setNomFoyer(noms[i]);
            demande.setHeuresCourant(source.getHeuresCourant());
            demande.setHeuresCoupure(source.getHeuresCoupure());
            demande.setNombreCycles(source.getNombreCycles());
            demande.setTypeSource(source.getTypeSource());
            demande.setReserveDepart(source.getReserveDepart());
            demande.setCapaciteMax(source.getCapaciteMax());
            demande.setPuissanceSourceKw(source.getPuissanceSourceKw());
            demande.setRendementPourcent(source.getRendementPourcent());
            demande.setConsommationLitresHeure(source.getConsommationLitresHeure());
            demande.setAppareils(appareilsParFoyer[i]);

            ResultatSimulation res = simuler(demande);

            int couverts = 0;
            for (CycleResultat c : res.getCycles()) {
                if (c.isCouverte()) {
                    couverts++;
                }
            }

            bilans[i] = new BilanFoyer(
                    noms[i],
                    res.getPuissanceTotaleKw(),
                    res.getEnergieP1ParCoupureKwh(),
                    res.getEnergieRechargeRequiseKwh(),
                    couverts,
                    res.getMessage());

            if (!"OK".equals(res.getStatut())) {
                toutOk = false;
            }
        }

        global.setBilans(bilans);
        global.setStatut(toutOk ? "OK" : "INCOMPLET");
        global.setToutesCoupuresCouvertes(toutOk);
        global.setNomFoyer("Comparaison de " + noms.length + " foyers");
        global.setMessage("Comparaison de " + noms.length + " foyers avec "
                + source.getNombreCycles() + " cycle(s) de "
                + source.getHeuresCourant() + " h de courant / "
                + source.getHeuresCoupure() + " h de coupure.");
        return global;
    }

    // ======================================================================
    // Méthodes privées (détail du calcul)
    // ======================================================================

    /** Somme des puissances (kW) des appareils ayant la priorité demandée. */
    public static double puissanceParPriorite(AppareilSimule[] appareils, int priorite) {
        double total = 0;
        if (appareils == null) {
            return 0;
        }
        for (AppareilSimule a : appareils) {
            if (a != null && a.getPriorite() == priorite) {
                total = total + a.puissanceKw();
            }
        }
        return total;
    }

    /**
     * Cas BATTERIE : la réserve est exprimée en kWh.
     * À chaque cycle : on retire l'énergie P1, puis on recharge (pendant la reprise).
     */
    private void simuleBatterie(ResultatSimulation r, DemandeSimulation d,
                                double energieP1, double energieFournie) {
        double reserve = Math.min(d.getReserveDepart(), d.getCapaciteMax());
        double capacite = d.getCapaciteMax();
        CycleResultat[] cycles = new CycleResultat[d.getNombreCycles()];

        boolean incomplet = false;
        int cyclesSimules = 0;

        for (int i = 0; i < d.getNombreCycles(); i++) {
            boolean couverte = reserve + 0.0001 >= energieP1;
            double consommee;

            if (couverte) {
                reserve = reserve - energieP1;
                consommee = energieP1;
            } else {
                // La réserve ne suffit pas : cette coupure n'est pas assurée.
                consommee = reserve;
                reserve = 0;
                incomplet = true;
            }

            // Pendant la reprise du courant, la batterie se recharge
            // sans dépasser sa capacité maximale (le surplus est perdu).
            double recharge = Math.min(energieFournie, capacite - reserve);
            reserve = reserve + recharge;

            String commentaire;
            if (couverte) {
                commentaire = "Coupure couverte par la batterie. Recharge pendant la reprise : "
                        + arrondi(recharge) + " kWh.";
            } else {
                commentaire = "Batterie insuffisante : seuls " + arrondi(consommee)
                        + " kWh sur " + arrondi(energieP1) + " kWh ont été fournis.";
            }

            cycles[i] = new CycleResultat(i + 1, arrondi(consommee), arrondi(recharge),
                    arrondi(reserve), couverte, commentaire);
            cyclesSimules++;

            if (incomplet) {
                break; // on s'arrête : les cycles suivants dépendraient d'un résultat faux
            }
        }

        r.setCycles(reduit(cycles, cyclesSimules));
        r.setCyclesSimules(cyclesSimules);
        r.setReserveFinale(arrondi(reserve));
        r.setToutesCoupuresCouvertes(!incomplet);
        r.setStatut(incomplet ? "INCOMPLET" : "OK");

        // Énergie que la batterie a réellement dû fournir sur l'ensemble des coupures.
        // Si la réserve s'épuise, on ne compte que l'énergie effectivement fournie.
        double energieTotale = 0;
        for (int i = 0; i < cyclesSimules; i++) {
            energieTotale = energieTotale + cycles[i].getEnergieCoupureKwh();
        }
        r.setEnergieTotaleCoupuresKwh(arrondi(energieTotale));

        if (incomplet) {
            r.setMessage("Résultat incomplet : la batterie s'épuise au cycle " + cyclesSimules
                    + ". Réserve restante : " + arrondi(reserve) + " kWh / "
                    + arrondi(capacite) + " kWh. Il faudrait une batterie plus grande,"
                    + " moins d'appareils P1 ou des coupures plus courtes.");
        } else {
            r.setMessage("Résultat théorique : la batterie couvre les " + cyclesSimules
                    + " coupures simulées. Réserve restante : " + arrondi(reserve)
                    + " kWh / " + arrondi(capacite) + " kWh.");
        }
    }

    /**
     * Cas GROUPE ÉLECTROGÈNE : la réserve est le carburant (en litres).
     * Conversion utilisée : litres = énergie / puissance nominale * consommation (L/h).
     * Cela suppose une consommation proportionnelle à l'énergie fournie.
     */
    private void simuleGroupe(ResultatSimulation r, DemandeSimulation d,
                              double energieP1, double energieFournie) {
        double capaciteLitres = d.getCapaciteMax();
        double litres = capaciteLitres * d.getReserveDepart() / 100.0;
        double conso = d.getConsommationLitresHeure();
        double puissanceGroupe = d.getPuissanceSourceKw();

        // Quantité de carburant que l'on peut remettre pendant une reprise
        double litresRechargeables = energieFournie / puissanceGroupe * conso;

        CycleResultat[] cycles = new CycleResultat[d.getNombreCycles()];
        boolean incomplet = false;
        int cyclesSimules = 0;
        double energieTotale = 0;

        for (int i = 0; i < d.getNombreCycles(); i++) {
            // Litres nécessaires pour fournir l'énergie des appareils P1
            double litresNecessaires = energieP1 / puissanceGroupe * conso;

            // Petite tolérance pour éviter les erreurs d'arrondi à la limite exacte
            boolean couverte = litres + 0.0001 >= litresNecessaires;
            double consommes;
            double energieFournieCycle;

            if (couverte) {
                litres = litres - litresNecessaires;
                consommes = litresNecessaires;
                energieFournieCycle = energieP1;
                energieTotale = energieTotale + energieP1;
            } else {
                // On ne peut fournir que l'énergie correspondant au carburant restant
                energieFournieCycle = litres / conso * puissanceGroupe;
                consommes = litres;
                litres = 0;
                incomplet = true;
            }

            // Pendant la reprise, le foyer refait le plein du réservoir (dans la limite de sa capacité)
            double recharge = Math.min(litresRechargeables, capaciteLitres - litres);
            litres = litres + recharge;

            String commentaire;
            if (couverte) {
                commentaire = "Coupure couverte par le groupe (" + arrondi(consommes)
                        + " L consommés). Plein refait : " + arrondi(recharge) + " L.";
            } else {
                commentaire = "Carburant insuffisant : " + arrondi(energieFournieCycle)
                        + " kWh fournis sur " + arrondi(energieP1) + " kWh demandés.";
            }

            cycles[i] = new CycleResultat(i + 1, arrondi(energieFournieCycle), 0,
                    arrondi(litres), couverte, commentaire);
            cyclesSimules++;

            if (incomplet) {
                break;
            }
        }

        r.setCycles(reduit(cycles, cyclesSimules));
        r.setCyclesSimules(cyclesSimules);
        r.setReserveFinale(arrondi(litres));
        r.setToutesCoupuresCouvertes(!incomplet);
        r.setStatut(incomplet ? "INCOMPLET" : "OK");
        r.setEnergieTotaleCoupuresKwh(arrondi(energieTotale));

        if (incomplet) {
            r.setMessage("Résultat incomplet : le carburant s'épuise au cycle " + cyclesSimules
                    + ". Réservoir restant : " + arrondi(litres) + " L / "
                    + arrondi(capaciteLitres) + " L. Il faudrait plus de carburant,"
                    + " moins d'appareils P1 ou des coupures plus courtes.");
        } else {
            r.setMessage("Résultat théorique : le groupe couvre les " + cyclesSimules
                    + " coupures simulées. Réservoir restant : " + arrondi(litres)
                    + " L / " + arrondi(capaciteLitres) + " L.");
        }
    }

    /**
     * Cas AUCUNE source : aucune énergie n'est fournie. On crée quand même
     * un cycle par coupure pour montrer l'énergie demandée et non fournie.
     */
    private void remplitCyclesSansSource(ResultatSimulation r, DemandeSimulation d,
                                         double energieP1) {
        CycleResultat[] cycles = new CycleResultat[d.getNombreCycles()];
        for (int i = 0; i < d.getNombreCycles(); i++) {
            cycles[i] = new CycleResultat(i + 1, 0, 0, -1, false,
                    "Aucune source : " + arrondi(energieP1)
                            + " kWh demandés par les appareils P1, aucun kWh fourni.");
        }
        r.setCycles(cycles);
        r.setCyclesSimules(d.getNombreCycles());
        r.setEnergieTotaleCoupuresKwh(0);
    }

    /**
     * Vérifie les paramètres avant de calculer.
     * Renvoie null si tout est correct, sinon un message d'erreur en français.
     * Utilisée par le service REST (400) et par le service SOAP (SOAP Fault).
     */
    public static String verifier(DemandeSimulation d) {
        if (d == null) {
            return "La demande de simulation est vide.";
        }
        if (d.getHeuresCourant() < 0 || d.getHeuresCourant() > 24) {
            return "Les heures de courant doivent être comprises entre 0 et 24.";
        }
        if (d.getHeuresCoupure() <= 0 || d.getHeuresCoupure() > 168) {
            return "Les heures de coupure doivent être supérieures à 0 et inférieures à 168.";
        }
        if (d.getNombreCycles() < 1 || d.getNombreCycles() > 50) {
            return "Le nombre de cycles doit être compris entre 1 et 50.";
        }
        if (d.getAppareils() == null || d.getAppareils().length == 0) {
            return "Ajoutez au moins un appareil à simuler.";
        }
        for (AppareilSimule a : d.getAppareils()) {
            if (a == null) {
                return "Un appareil de la liste est vide.";
            }
            if (a.getPuissanceW() <= 0 || a.getPuissanceW() > 20000) {
                return "La puissance de l'appareil '" + a.getNom()
                        + "' doit être comprise entre 0 et 20000 W.";
            }
            if (a.getQuantite() < 1 || a.getQuantite() > 50) {
                return "La quantité de l'appareil '" + a.getNom()
                        + "' doit être comprise entre 1 et 50.";
            }
            if (a.getPriorite() < 1 || a.getPriorite() > 3) {
                return "La priorité de l'appareil '" + a.getNom()
                        + "' doit être 1, 2 ou 3.";
            }
        }

        if (d.getTypeSource() == TypeSource.BATTERIE) {
            if (d.getCapaciteMax() <= 0 || d.getCapaciteMax() > 1000) {
                return "La capacité maximale de la batterie doit être comprise entre 0 et 1000 kWh.";
            }
            if (d.getReserveDepart() < 0 || d.getReserveDepart() > d.getCapaciteMax()) {
                return "La réserve de départ doit être comprise entre 0 et la capacité maximale.";
            }
            if (d.getPuissanceSourceKw() < 0 || d.getPuissanceSourceKw() > 100) {
                return "La puissance du chargeur doit être comprise entre 0 et 100 kW.";
            }
            if (d.getRendementPourcent() < 1 || d.getRendementPourcent() > 100) {
                return "Le rendement doit être compris entre 1 et 100 %.";
            }
        }
        if (d.getTypeSource() == TypeSource.GROUPE) {
            if (d.getCapaciteMax() <= 0 || d.getCapaciteMax() > 10000) {
                return "La capacité du réservoir doit être comprise entre 0 et 10000 litres.";
            }
            if (d.getReserveDepart() < 0 || d.getReserveDepart() > 100) {
                return "Le niveau du réservoir doit être un pourcentage entre 0 et 100.";
            }
            if (d.getConsommationLitresHeure() <= 0 || d.getConsommationLitresHeure() > 100) {
                return "La consommation du groupe doit être comprise entre 0 et 100 litres par heure.";
            }
            if (d.getPuissanceSourceKw() <= 0 || d.getPuissanceSourceKw() > 500) {
                return "La puissance du groupe doit être comprise entre 0 et 500 kW.";
            }
        }
        return null; // tout est correct
    }

    /** Arrondit à 3 chiffres après la virgule (pour un affichage propre). */
    public static double arrondi(double valeur) {
        return Math.round(valeur * 1000.0) / 1000.0;
    }

    /** Garde seulement les "n" premiers cycles d'un tableau (retourne un tableau plus court). */
    private CycleResultat[] reduit(CycleResultat[] cycles, int n) {
        CycleResultat[] resultat = new CycleResultat[n];
        for (int i = 0; i < n; i++) {
            resultat[i] = cycles[i];
        }
        return resultat;
    }
}
