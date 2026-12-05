# WattPlan — simulateur de réserve d'énergie

**Mini-projet « Architecture SOA et services web » — LSI3 — Faculté des Sciences de Sfax — 2026-2027**
**Binôme : Mohamed Khabou & Yassine Lamouchi**

WattPlan aide un foyer à savoir combien de temps sa réserve d'énergie (batterie, groupe
électrogène) tient pendant les coupures : l'utilisateur décrit ses appareils, sa source de secours
et un scénario de coupures ; l'application calcule l'énergie nécessaire et la réserve restante sur
plusieurs cycles.

> ⚠️ **Estimations théoriques.** WattPlan ne prédit pas les coupures et ne garantit pas la sécurité
> d'une installation électrique.

---

## Sommaire

1. [Démarrage dans IntelliJ — rien à installer d'autre que le JDK](#1-démarrage-dans-intellij--rien-à-installer-dautre-que-le-jdk)
2. [Les trois configurations de lancement](#2-les-trois-configurations-de-lancement)
3. [La base de données : SQLite, rien à préparer](#3-la-base-de-données--sqlite-rien-à-préparer)
4. [Vérifier que tout fonctionne](#4-vérifier-que-tout-fonctionne)
5. [Variante ligne de commande](#5-variante-ligne-de-commande)
6. [Déployer le vrai Tomcat (pour le livrable .war)](#6-déployer-le-vrai-tomcat-pour-le-livrable-war)
7. [Le script `demarrer.bat`](#7-le-script-demarrerbat)
8. [Tester : interface, SoapUI, Postman, JUnit](#8-tester--interface-soapui-postman-junit)
9. [Arrêter le projet](#9-arrêter-le-projet)
10. [Problèmes fréquents](#10-problèmes-fréquents)
11. [Structure du dépôt](#11-structure-du-dépôt)
12. [Annexe — Linux / macOS](#12-annexe--linux--macos)

---

## 1. Démarrage dans IntelliJ — rien à installer d'autre que le JDK

**Ce qu'il faut sur la machine : un JDK et IntelliJ IDEA. C'est tout.**
Pas de Maven à installer (IntelliJ l'embarque), pas de Tomcat (le projet en embarque un),
pas de serveur de base de données (SQLite est un simple fichier).

| Besoin                          | Fourni par                                                             | À installer ? |
| ------------------------------- | ---------------------------------------------------------------------- | ------------- |
| Maven                           | IntelliJ (« Bundled Maven 3 »)                                         | ❌ non        |
| Tomcat                          | bibliothèque `tomcat-embed-core` déclarée dans `wattplan-rest/pom.xml` | ❌ non        |
| Base de données                 | SQLite : un fichier `wattplan.db` créé au premier lancement            | ❌ non        |
| Maven dans le `PATH` de Windows | inutile dans ce parcours                                               | ❌ non        |
| JDK 17 ou 21                    | <https://adoptium.net>                                                 | ✅ oui        |

### Étape A — Ouvrir le projet

1. IntelliJ → **File → Open** → sélectionner le dossier **`wattplan`** (celui qui contient `pom.xml`).
2. Si IntelliJ demande _Trust project_, accepter.
3. Attendre la fin de l'import Maven : les 4 modules apparaissent à gauche.
4. Vérifier que Maven est bien celui d'IntelliJ : **File → Settings → Build, Execution, Deployment →
   Build Tools → Maven** → _Maven home path_ = **Bundled (Maven 3)**.

### Étape B — Compiler une seule fois

Panneau **Maven** (bord droit) → `wattplan` → **Lifecycle** → double-clic sur **`install`**.

Cette commande, exécutée une seule fois, compile les 4 modules, **génère le proxy SOAP**
(`tn.wattplan.client.generated.*`) à partir de `docs/wsdl/ServiceSimulation.wsdl`, et installe les
modules dans le dépôt Maven local.

> La première exécution télécharge les dépendances (dont le pilote SQLite `sqlite-jdbc`) :
> prévoir Internet une à deux minutes. Ne sautez pas cette étape, sinon IntelliJ ne trouve pas
> les classes `tn.wattplan.client.generated`.

### Étape C — Lancer les trois configurations

Elles sont **fournies dans `.run/`** et apparaissent dans la liste déroulante en haut à droite.
Lancez-les dans cet ordre, chacune restant active :

| Ordre | Configuration                          | Ce qu'elle démarre               | Adresse                                          |
| ----- | -------------------------------------- | -------------------------------- | ------------------------------------------------ |
| 1     | **1 - Service SOAP**                   | `ServeurSOAP.main()`             | <http://localhost:8686/wattplan?wsdl>            |
| 2     | **2 - Service REST (Tomcat embarqué)** | `LanceurREST.main()`             | <http://localhost:8080/wattplan-rest/api/foyers> |
| 3     | **3 - Interface WattPlan**             | `Lanceur.main()` → fenêtre Swing | —                                                |

Si la liste est vide (projet ouvert avant l'ajout de `.run/`), lancez directement les classes :

- `wattplan-soap/src/main/java/tn/wattplan/soap/serveur/ServeurSOAP.java`
- `wattplan-rest/src/main/java/tn/wattplan/rest/dev/LanceurREST.java`
- `wattplan-client/src/main/java/tn/wattplan/client/ui/Lanceur.java`

> Au **premier** lancement du service REST, un fichier `wattplan.db` apparaît dans
> `wattplan-rest/` : c'est la base, créée et remplie automatiquement.

---

## 2. Les trois configurations de lancement

| Configuration          | Classe `main`                          | Port | À savoir                                               |
| ---------------------- | -------------------------------------- | ---- | ------------------------------------------------------ |
| 1 - Service SOAP       | `tn.wattplan.soap.serveur.ServeurSOAP` | 8686 | publie le WSDL, renvoie les `S:Fault`                  |
| 2 - Service REST       | `tn.wattplan.rest.dev.LanceurREST`     | 8080 | Tomcat embarqué, contexte `/wattplan-rest`, API `/api` |
| 3 - Interface WattPlan | `tn.wattplan.client.ui.Lanceur`        | —    | consomme les deux services                             |

Ordre conseillé : **SOAP → REST → interface**. L'interface tolère l'absence d'un service : les
onglets 3 (SOAP) et 1/2/4/5 (REST) sont indépendants, et l'option _« Calcul local »_ de l'onglet 2
calcule sans aucun service.

**Comment le REST tourne sans Tomcat installé :** `LanceurREST` démarre une instance Tomcat en
mémoire (port 8080) et y installe la servlet Jersey — même conteneur, même code, même URL que le
`.war`. La bibliothèque `tomcat-embed-core` est **exclue du `.war`** livré : celui-ci reste destiné
à un vrai Tomcat.

---

## 3. La base de données : SQLite, rien à préparer

SQLite est une base **embarquée** : elle tient dans un seul fichier, il n'y a aucun serveur à
installer, aucun utilisateur, aucun mot de passe, aucun import à faire.

### Ce qui se passe au premier lancement

1. Hibernate lit `wattplan-rest/src/main/resources/META-INF/persistence.xml` (unité `WattPlanPU`,
   URL `jdbc:sqlite:wattplan.db`, dialecte SQLite).
2. Il **crée le fichier** `wattplan.db` et les 4 tables (`foyer`, `appareil`, `source_secours`,
   `journal_coupure`) grâce à `hibernate.hbm2ddl.auto=update`.
3. La classe `DonneesDemo` détecte que la table `foyer` est vide et insère le jeu de test :
   **3 foyers, 13 appareils, 3 sources, 6 coupures**.
4. Aux lancements suivants, la base n'est pas vide : rien n'est réinséré, vos données restent.

### Où est le fichier ?

Dans le **dossier de travail** de l'application :

| Lancement                                        | Emplacement de `wattplan.db`                                  |
| ------------------------------------------------ | ------------------------------------------------------------- |
| Configuration IntelliJ « 2 - Service REST »      | `wattplan-rest/wattplan.db`                                   |
| `java -cp … LanceurREST` depuis `wattplan-rest/` | `wattplan-rest/wattplan.db`                                   |
| `.war` déployé sur un Tomcat installé            | dossier de démarrage de Tomcat (`bin/wattplan.db` par défaut) |

### Repartir de zéro

Arrêter l'application, supprimer `wattplan.db`, relancer : le fichier et les données de démonstration
sont recréés.

### Voir et modifier les données sans coder

- **IntelliJ** : panneau **Database** (View → Tool Windows → Database) → **+** → _Data Source_ →
  **SQLite** → fichier `wattplan-rest/wattplan.db` → _Download missing driver files_ → **OK**.
  On peut alors écrire du SQL dans la console et voir les tables.
- **DB Browser for SQLite** (<https://sqlitebrowser.org>, gratuit) : ouvrir le fichier, onglet
  _Parcourir les données_.
- Le fichier `sql/wattplan_db.sql` contient le **schéma complet et les données** en lecture : il sert
  de référence, pas d'étape d'installation.

---

## 4. Vérifier que tout fonctionne

| Vérification          | Adresse                                            | Résultat attendu                                                        |
| --------------------- | -------------------------------------------------- | ----------------------------------------------------------------------- |
| Contrat SOAP          | <http://localhost:8686/wattplan?wsdl>              | XML avec les blocs `types`, `message`, `portType`, `binding`, `service` |
| Schéma du service     | <http://localhost:8686/wattplan?xsd=1>             | types décrits, dont l'énumération `typeSource`                          |
| REST — lecture        | <http://localhost:8080/wattplan-rest/api/foyers>   | JSON des 3 foyers                                                       |
| REST — validation XML | <http://localhost:8080/wattplan-rest/api/xml/etat> | `DOCUMENT VALIDE`, 3 foyers, 13 appareils, 840 minutes                  |
| REST — XPath          | <http://localhost:8080/wattplan-rest/api/xpath>    | requêtes et résultats, dont `2307`                                      |
| Interface             | onglet 1                                           | la liste des foyers s'affiche                                           |
| Simulation            | onglet 2 → **Lancer**                              | réserve finale **3.876 kWh** (interface) / **3.84 kWh** en SOAP et REST |

---

## 5. Variante ligne de commande

Utile seulement si vous **avez déjà** Maven dans le `PATH` (`mvn -version` doit répondre).

```bat
cd /d C:\chemin\vers\wattplan
mvn clean install -DskipTests

mvn -q -pl wattplan-rest dependency:build-classpath -Dmdep.outputFile=cp.txt
set /p CP=<cp.txt
java -cp "wattplan-rest\target\classes;wattplan-commun\target\classes;%CP%" tn.wattplan.rest.dev.LanceurREST
```

> ⚠️ N'utilisez **pas** `mvn -pl wattplan-rest exec:java` : le plugin Maven isole le classpath et
> Hibernate n'est alors pas détecté (`No Persistence provider`). Passez par IntelliJ ou `java -cp`.

---

## 6. Déployer le vrai Tomcat (pour le livrable .war)

Facultatif, pour montrer le déploiement classique en soutenance.

1. Télécharger **Tomcat 10.1** (`zip`) : <https://tomcat.apache.org/download-10.cgi> →
   décompresser dans `C:\tomcat10`.
2. Définir la variable d'environnement, puis rouvrir le terminal :
   ```bat
   setx CATALINA_HOME "C:\tomcat10"
   ```
3. Construire et déployer :
   ```bat
   mvn clean install -DskipTests
   copy /y wattplan-rest\target\wattplan-rest.war "%CATALINA_HOME%\webapps\"
   call "%CATALINA_HOME%\bin\startup.bat"
   ```
4. Attendre ~15 s, puis <http://localhost:8080/wattplan-rest/api/foyers> : la base est créée dans
   le dossier de démarrage de Tomcat.

Sous IntelliJ **Ultimate** : **Run → Edit Configurations → + → Tomcat Server → Local** → onglet
_Deployment_ → **+** → _Artifact_ → `wattplan-rest:war exploded` → **Run**.
La version **Community** n'a pas cette intégration : c'est pourquoi le lanceur `LanceurREST` existe.

Arrêt : `call "%CATALINA_HOME%\bin\shutdown.bat"`.

---

## 7. Le script `demarrer.bat`

Il enchaîne la chaîne « ligne de commande » : vérification de `java`/`mvn`, compilation, démarrage
du SOAP, déploiement du `.war`, attente réelle des deux services, lancement de l'interface.
Il exige donc **Maven dans le `PATH`** et **Tomcat installé** — inutile si vous travaillez dans
IntelliJ (section 1). Aucune étape de base de données : SQLite se crée toute seule.

| Symptôme                             | Cause                                      | Solution                                                               |
| ------------------------------------ | ------------------------------------------ | ---------------------------------------------------------------------- |
| La fenêtre s'ouvre et se ferme       | fichier réenregistré en fins de ligne Unix | enregistrer en **CRLF** (Notepad++ : _Édition → Conversion → Windows_) |
| « Windows a protégé votre PC »       | fichier marqué comme téléchargé            | clic droit → **Propriétés** → **Débloquer**                            |
| `'mvn' n'est pas reconnu`            | Maven absent du `PATH`                     | utilisez plutôt IntelliJ (section 1)                                   |
| `'cp' n'est pas reconnu`             | commande Linux sous Windows                | sous Windows : **`copy /y`**                                           |
| `'$CATALINA_HOME' n'est pas reconnu` | syntaxe Linux                              | sous Windows : **`%CATALINA_HOME%`**                                   |

---

## 8. Tester : interface, SoapUI, Postman, JUnit

### 8.1 Interface graphique (le plus rapide)

| Onglet                  | Ce qu'il fait                                                     | Service appelé                |
| ----------------------- | ----------------------------------------------------------------- | ----------------------------- |
| 1. Foyers & appareils   | ajouter / modifier / supprimer un foyer, ses appareils, sa source | REST                          |
| 2. Simulation           | scénario courant / coupure, tableau des cycles                    | REST `POST /api/simulation`   |
| 3. Test SOAP            | appelle le service SOAP via le proxy généré                       | SOAP                          |
| 4. Journal des coupures | déclarer, modifier, supprimer une coupure                         | REST                          |
| 5. XML & XPath          | valide le XML avec le XSD, exécute une requête XPath              | REST `/api/xml`, `/api/xpath` |

### 8.2 SoapUI

**File → Import Project** → `docs\soap\projet-soapui.xml`.
Requête `simuler` → **Submit** : `reserveFinale = 3.84`, `statut = OK`.
Requête priorité 4 → **Submit** : `S:Fault` « La priorité de l'appareil … doit être 1, 2 ou 3. »

Sans SoapUI :

```bat
curl -X POST -H "Content-Type: text/xml; charset=UTF-8" --data-binary @docs\soap\requete-simuler.xml http://localhost:8686/wattplan
```

### 8.3 Postman

Importer `docs\rest\WattPlan.postman_collection.json` (24 requêtes) : Foyers → Appareils →
Sources → Journal → Simulation → XML.

### 8.4 Tests unitaires

Dans IntelliJ : clic droit sur `wattplan-commun/src/test/java` → **Run 'All Tests'**.
En ligne de commande : `mvn test`. → **9 tests**, 0 échec.

---

## 9. Arrêter le projet

- IntelliJ : bouton **Stop** (carré rouge) pour chacune des trois configurations.
- Tomcat installé : `call "%CATALINA_HOME%\bin\shutdown.bat"`.
- Port encore occupé :
  ```bat
  netstat -ano | findstr :8080
  taskkill /PID <numero> /F
  ```

---

## 10. Problèmes fréquents

| Message                                                        | Cause                                            | Solution                                             |
| -------------------------------------------------------------- | ------------------------------------------------ | ---------------------------------------------------- |
| `Cannot resolve symbol 'generated'` / `ClientSOAP` introuvable | proxy SOAP non généré                            | panneau Maven → double-clic sur **install**          |
| `No Persistence provider for EntityManager named WattPlanPU`   | lancement par `mvn exec:java`                    | lancer `LanceurREST` depuis IntelliJ (ou `java -cp`) |
| `No suitable driver found for jdbc:sqlite:…`                   | pilote absent du classpath                       | relancer **install** (dépendance `sqlite-jdbc`)      |
| Les listes sont vides dans l'interface                         | base vide ou fichier `.db` d'un autre dossier    | supprimer `wattplan.db` et relancer (section 3)      |
| `SQLITE_BUSY` / `database is locked`                           | deux instances du service ouvertes en même temps | arrêter l'ancienne exécution (section 9)             |
| `Port 8080 already in use`                                     | ancienne exécution encore active                 | Stop dans IntelliJ, ou `taskkill`                    |
| `Connection refused` dans l'interface                          | SOAP ou REST non démarré                         | configurations 1 et 2                                |
| `BUILD FAILURE` au premier `install`                           | pas d'Internet                                   | se connecter et relancer                             |
| `release version 17 not supported`                             | JDK trop ancien dans IntelliJ                    | **File → Project Structure → SDK** = JDK 17 ou 21    |

---

## 11. Structure du dépôt

```
wattplan/
├── pom.xml                     projet Maven multi-modules (Java 17)
├── README.md                   ce fichier
├── demarrer.bat                démarrage tout-en-un Windows (Maven + Tomcat requis)
├── demarrer.sh                 démarrage tout-en-un Linux / macOS
├── .gitignore                  exclut target/, .idea/, *.war, *.db
├── .run/                       configurations IntelliJ prêtes (SOAP, REST, interface)
├── sql/wattplan_db.sql         schéma + données SQLite (document de référence)
├── docs/
│   ├── rapport-wattplan.pdf    rapport complet (28 pages)
│   ├── rapport.html            source du rapport
│   ├── guide-video.pdf         guide de tournage de la vidéo (8 pages)
│   ├── script-video.md         script de la vidéo (3 min max)
│   ├── fiche-feedback.docx     fiche d'évaluation par les pairs, remplie
│   ├── architecture.svg        schéma d'architecture
│   ├── captures/               captures d'écran du rapport
│   ├── wsdl/                   WSDL + XSD livrés (génération du proxy)
│   ├── soap/                   requêtes SOAP + projet SoapUI
│   ├── rest/                   collection Postman + corps JSON d'exemple
│   └── tests/journal-tests.txt journal des tests réellement exécutés
├── wattplan-commun/            moteur de calcul, modèles, XML / XSD / XPath / XSLT
├── wattplan-soap/              service SOAP (port 8686)
├── wattplan-rest/              service REST (port 8080, /wattplan-rest/api)
│   ├── src/main/java/tn/wattplan/rest/dao/DonneesDemo.java    jeu de test au 1er lancement
│   └── src/main/java/tn/wattplan/rest/dev/LanceurREST.java    Tomcat embarqué (développement)
└── wattplan-client/            interface Swing (5 onglets) + clients REST et SOAP
```

---

## 12. Annexe — Linux / macOS

```bash
cd /chemin/vers/wattplan
mvn clean install -DskipTests

mvn -q -pl wattplan-rest dependency:build-classpath -Dmdep.outputFile=/tmp/cp.txt
java -cp "wattplan-rest/target/classes:wattplan-commun/target/classes:$(cat /tmp/cp.txt)" \
     tn.wattplan.rest.dev.LanceurREST        # terminal 1 : REST (sans Tomcat)
java -jar wattplan-soap/target/wattplan-soap.jar   # terminal 2 : SOAP
mvn -pl wattplan-client exec:java                  # terminal 3 : interface
```

Déploiement Tomcat classique :

```bash
cp wattplan-rest/target/wattplan-rest.war "$CATALINA_HOME/webapps/"
"$CATALINA_HOME/bin/startup.sh"
```
