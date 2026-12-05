# Script de la vidéo — WattPlan (3 minutes maximum)

> **Version courte, 8 séquences, 179 secondes.** Le guide complet — ce qui est filmé,
> ce qui est dit, la justification de chaque technologie — est dans
> [`guide-video.pdf`](guide-video.pdf) (8 pages). Ce fichier est la version texte,
> à imprimer ou à relire avant d'enregistrer.

**Format** : capture d'écran 1080p + voix off, curseur visible, aucune fenêtre parasite.

---

## Découpage minuté

| Temps | Durée | Séquence | À l'écran | Ce que l'on dit (résumé) |
|---|---|---|---|---|
| 0:00 – 0:12 | 12 s | Accroche | Diapositive de titre : WattPlan, binôme, LSI3 | WattPlan calcule combien de temps la réserve d'énergie d'un foyer tient pendant les coupures |
| 0:12 – 0:33 | 21 s | Le problème | Schéma 1 h de courant / 2 h de coupure, batterie, groupe | Le calcul se fait de tête ; l'outil le fait sur plusieurs cycles |
| 0:33 – 1:10 | 37 s | **Architecture** | `docs/architecture.svg` en plein écran | Projet Maven de 4 modules : client Swing, service SOAP (8686), service REST sur Tomcat (8080) avec une base SQLite via JPA, module commun avec le moteur |
| 1:10 – 1:42 | 32 s | **Justification des choix** | Diapositive SOAP / REST, puis `pom.xml` | SOAP = opération métier (WSDL, Fault) ; REST = ressources (URL, verbes, codes) ; Jakarta EE 10, JAX-WS, Jersey, Hibernate, XSD |
| 1:42 – 2:02 | 20 s | Démonstration SOAP | SoapUI : `simuler` puis requête en erreur | Réserve finale 3.84 kWh ; priorité 4 → SOAP Fault en français |
| 2:02 – 2:25 | 23 s | Démonstration REST + interface | Postman `POST /simulation`, onglet Simulation, onglet Journal | Même résultat en JSON ; l'interface consomme les deux services |
| 2:25 – 2:47 | 22 s | Cohérence et qualité | `mvn test` (9/9), `/api/xml/etat`, requête XPath | Deux canaux, un seul moteur ; XSD, XPath, 9 tests, code en couches |
| 2:47 – 2:59 | 12 s | Conclusion | 3 chiffres : 13 appareils, 6 coupures, 9 tests | Estimations théoriques ; merci de votre attention |

Total : 179 s, soit 3 secondes de marge.

---

## Texte intégral de la voix off (393 mots)

> **0:00** Bonjour. Voici WattPlan, le simulateur que nous avons développé : il calcule combien de
> temps la réserve d'énergie d'un foyer tient pendant les coupures de courant.
>
> **0:12** En Tunisie, un foyer vit souvent une heure de courant pour deux heures de coupure. Il
> faut alors décider quels appareils garder, dans quel ordre, et quelle batterie prévoir. Ce calcul
> se fait aujourd'hui de tête ; WattPlan le fait sur plusieurs cycles.
>
> **0:33** L'application est un projet Maven de quatre modules. En haut, le poste client Java Swing,
> avec ses cinq onglets, qui appelle les services. Au milieu, deux services web : SOAP sur le port
> 8686 pour l'opération de simulation ; REST déployé sur Tomcat, pour les foyers, les appareils et
> le journal des coupures, avec une base SQLite derrière JPA. En bas, le module commun : le moteur
> de calcul, les modèles et les outils XML, partagés par les deux services. Le moteur n'est donc
> écrit qu'une seule fois.
>
> **1:10** Pourquoi deux services ? SOAP sert une opération métier : le WSDL publie un contrat fort
> et une erreur devient un SOAP Fault normalisé. REST sert des ressources persistantes : des URL qui
> nomment les foyers, les verbes GET, POST, PUT, DELETE, et des codes de statut explicites. Les
> bibliothèques suivent la même logique : Jakarta EE 10, JAX-WS pour SOAP, Jersey pour REST,
> Hibernate pour la base SQLite, un schéma XSD pour valider le XML.
>
> **1:42** Côté SOAP : batterie de cinq kilowattheures, réserve de départ quatre virgule deux, trois
> cycles. Réponse : statut OK, réserve finale trois virgule quatre-vingt-quatre. Avec une priorité
> quatre, valeur interdite par le schéma, le serveur renvoie un Fault lisible en français.
>
> **2:02** Côté REST, la même simulation renvoie du JSON, avec le détail des cycles. Et l'interface
> consomme réellement les deux services : ici la simulation, le tableau des cycles et la réserve qui
> passe de quatre virgule deux à trois virgule huit-sept-six ; là le journal des coupures, lu dans
> la base SQLite.
>
> **2:25** Deux canaux, un seul moteur : mêmes entrées, mêmes sorties, c'est la preuve que
> l'architecture tient. Le XML est validé par un schéma XSD et interrogé par XPath ; neuf tests
> unitaires couvrent le moteur, et le code est séparé en couches : service, métier, modèle,
> persistance.
>
> **2:47** Ces résultats restent des estimations théoriques : l'outil aide à décider, il ne garantit
> pas la sécurité d'une installation. Merci de votre attention.

---

## À vérifier avant l'envoi

- [ ] Durée **≤ 3 min 00 s**.
- [ ] Les quatre modules sont nommés et visibles sur la figure.
- [ ] SOAP **et** REST sont justifiés, pas seulement montrés.
- [ ] Le SOAP Fault et les codes REST (200, 404, 409) apparaissent à l'écran.
- [ ] Texte lisible sans zoom, aucun temps mort de chargement.
- [ ] La mention « estimations théoriques » est prononcée.
