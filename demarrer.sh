#!/usr/bin/env bash
# ============================================================================
#  WattPlan - script de démarrage pour Linux / macOS
#  Usage :  ./demarrer.sh        (depuis le dossier wattplan/)
#  Prérequis : JDK 17+, Maven, Tomcat décompressé (variable
#              CATALINA_HOME facultative, sinon ./tomcat est utilisé).
# ============================================================================
set -u

RACINE="$(cd "$(dirname "$0")" && pwd)"
cd "$RACINE"

bleu()  { printf '\033[1;34m%s\033[0m\n' "$*"; }
vert()  { printf '\033[1;32m%s\033[0m\n' "$*"; }
rouge() { printf '\033[1;31m%s\033[0m\n' "$*"; }

bleu "1/5 - Vérification de l'environnement"
command -v java >/dev/null || { rouge "Java introuvable. Installez un JDK 17 ou plus."; exit 1; }
command -v mvn  >/dev/null || { rouge "Maven introuvable. Installez Maven 3.9 ou plus."; exit 1; }
java -version 2>&1 | head -1
mvn -v 2>&1 | head -1

bleu "2/5 - Compilation du projet (sans les tests)"
mvn -q clean install -DskipTests || { rouge "La compilation a échoué."; exit 1; }
vert "Compilation terminée."

bleu "3/5 - Service SOAP (port 8686) dans un terminal séparé"
# Le jar « avec dépendances » contient la bibliothèque JAXB : sans elle, les
# SOAP Fault ne peuvent pas être sérialisés. C'est le mode de lancement fiable.
( java -jar wattplan-soap/target/wattplan-soap.jar > /tmp/wattplan-soap.log 2>&1 & )
echo "  Démarrage en cours… (journal : /tmp/wattplan-soap.log)"
for i in $(seq 1 40); do
  sleep 2
  if curl -s -m 2 -o /dev/null "http://localhost:8686/wattplan?wsdl"; then
    vert "  Service SOAP disponible : http://localhost:8686/wattplan?wsdl"
    break
  fi
  if [ "$i" -eq 40 ]; then rouge "  Le service SOAP ne répond pas. Voir /tmp/wattplan-soap.log"; fi
done

bleu "4/5 - Service REST (Tomcat, port 8080)"
if curl -s -m 2 -o /dev/null http://localhost:8080/wattplan-rest/api/foyers; then
  vert "  Tomcat répond déjà, déploiement ignoré."
else
  TOMCAT="${CATALINA_HOME:-$RACINE/tomcat}"
  if [ -d "$TOMCAT/webapps" ]; then
    cp wattplan-rest/target/wattplan-rest.war "$TOMCAT/webapps/" && \
      ( "$TOMCAT/bin/startup.sh" >/dev/null 2>&1 & )
    echo "  Déploiement du .war dans $TOMCAT/webapps"
    for i in $(seq 1 30); do
      sleep 2
      if curl -s -m 2 -o /dev/null http://localhost:8080/wattplan-rest/api/foyers; then
        vert "  Service REST disponible : http://localhost:8080/wattplan-rest/api/foyers"
        break
      fi
      if [ "$i" -eq 30 ]; then rouge "  Tomcat ne répond pas (vérifier CATALINA_HOME et les journaux)."; fi
    done
  else
    rouge "  Tomcat introuvable. Définissez CATALINA_HOME ou copiez le .war à la main."
  fi
fi

bleu "5/5 - Lancement de l'interface graphique"
# Le proxy SOAP est déjà généré à l'étape 2, à partir du WSDL enregistré dans
# docs/wsdl/. On vérifie simplement qu'il est présent.
if [ -d wattplan-client/target/generated-sources/wsimport ]; then
  vert "  Proxy SOAP présent (généré à l'étape 2 depuis docs/wsdl/)."
else
  rouge "  Proxy SOAP absent : relancez la compilation (étape 2)."
fi

mvn -q -pl wattplan-client exec:java
