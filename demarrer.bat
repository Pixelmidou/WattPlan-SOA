@echo off
REM ===========================================================================
REM  WattPlan - demarrage complet sous Windows (cmd.exe)
REM  Double-cliquez sur ce fichier, ou lancez-le depuis une invite "cmd".
REM  Ne le lancez pas depuis PowerShell : utilisez cmd, ou double-clic.
REM  Fichier volontairement sans accents (encodage sur : code page 850/437).
REM ===========================================================================
setlocal
cd /d "%~dp0"

echo ===========================================================
echo   WattPlan - demarrage automatique
echo   Dossier : %cd%
echo ===========================================================
echo.

REM --- 1. Outils ------------------------------------------------------------
where java >nul 2>nul
if errorlevel 1 goto erreur_java
where mvn >nul 2>nul
if errorlevel 1 goto erreur_maven

echo [1/5] Verification des outils
java -version 2>&1 | findstr /i "version"
call mvn -version | findstr /i "Apache Maven"
echo.

REM --- 2. Compilation -------------------------------------------------------
echo [2/5] Compilation du projet (environ 1 minute la premiere fois)
call mvn -q clean install -DskipTests
if errorlevel 1 goto erreur_build
if not exist "wattplan-soap\target\wattplan-soap.jar" goto erreur_build
if not exist "wattplan-rest\target\wattplan-rest.war" goto erreur_build
echo       OK : wattplan-soap\target\wattplan-soap.jar
echo       OK : wattplan-rest\target\wattplan-rest.war
echo.

REM --- 3. Base de donnees ---------------------------------------------------
REM --- 4. Service SOAP ------------------------------------------------------
echo [3/5] Demarrage du service SOAP (port 8686)
start "WattPlan SOAP - ne pas fermer" cmd /k "java -jar wattplan-soap\target\wattplan-soap.jar"
set /a ESSAIS=0
:attente_soap
set /a ESSAIS+=1
powershell -NoProfile -Command "try { [void](Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 'http://localhost:8686/wattplan?wsdl'); exit 0 } catch { exit 1 }" >nul 2>nul
if not errorlevel 1 goto soap_pret
if %ESSAIS% GEQ 30 goto erreur_soap
timeout /t 2 /nobreak >nul
goto attente_soap
:soap_pret
echo       OK : http://localhost:8686/wattplan?wsdl
echo.

REM --- 5. Service REST (Tomcat) --------------------------------------------
echo [4/5] Deploiement du service REST sur Tomcat (port 8080)
if "%CATALINA_HOME%"=="" goto tomcat_absent
if not exist "%CATALINA_HOME%\bin\startup.bat" goto tomcat_absent
copy /y "wattplan-rest\target\wattplan-rest.war" "%CATALINA_HOME%\webapps\" >nul
if errorlevel 1 goto erreur_copie
call "%CATALINA_HOME%\bin\startup.bat"
set /a ESSAIS=0
:attente_rest
set /a ESSAIS+=1
powershell -NoProfile -Command "try { [void](Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 'http://localhost:8080/wattplan-rest/api/foyers'); exit 0 } catch { exit 1 }" >nul 2>nul
if not errorlevel 1 goto rest_pret
if %ESSAIS% GEQ 40 goto erreur_rest
timeout /t 2 /nobreak >nul
goto attente_rest
:rest_pret
echo       OK : http://localhost:8080/wattplan-rest/api/foyers
echo.
goto interface

:tomcat_absent
echo       ATTENTION : CATALINA_HOME n'est pas defini.
echo       Le service REST ne sera pas demarre automatiquement.
echo.
echo       Deux solutions :
echo         1. Definir la variable puis relancer ce script :
echo              setx CATALINA_HOME "C:\tomcat10"
echo              (fermer et rouvrir le terminal)
echo         2. Deployer a la main dans IntelliJ (voir README, section 5).
echo.
pause

REM --- 6. Interface graphique ----------------------------------------------
:interface
echo [5/5] Lancement de l'interface graphique
echo       (fermer la fenetre de l'interface pour terminer la demonstration)
call mvn -q -pl wattplan-client exec:java
if errorlevel 1 goto erreur_client
echo.
echo ===========================================================
echo   Termine. Pour arreter : fermer la fenetre SOAP,
echo   puis "%CATALINA_HOME%\bin\shutdown.bat"
echo ===========================================================
pause
goto fin

REM --- Erreurs --------------------------------------------------------------
:erreur_java
echo.
echo ERREUR : Java introuvable.
echo   Installez un JDK 17 ou 21 (https://adoptium.net), puis ajoutez son
echo   dossier bin au PATH. Verifiez avec :  java -version
echo.
pause
goto fin

:erreur_maven
echo.
echo ERREUR : Maven introuvable dans le PATH.
echo   Deux solutions :
echo     1. travailler dans IntelliJ, qui contient deja Maven (README section 1) ;
echo     2. installer Maven 3.9 (https://maven.apache.org/download.cgi) et
echo        ajouter son dossier bin au PATH, puis verifier :  mvn -version
echo.
pause
goto fin

:erreur_build
echo.
echo ERREUR : la compilation a echoue.
echo   Relancez la commande complete pour voir le detail :
echo       mvn clean install -DskipTests
echo   Causes les plus frequentes : pas de connexion Internet au premier
echo   lancement, ou JDK absent / trop ancien.
echo.
pause
goto fin

:erreur_soap
echo.
echo ERREUR : le service SOAP n'a pas repondu sur le port 8686.
echo   Regardez la fenetre "WattPlan SOAP - ne pas fermer" : elle affiche
echo   l'erreur exacte. Le port est peut-etre deja utilise par un ancien
echo   processus :  netstat -ano ^| findstr :8686
echo.
pause
goto fin

:erreur_rest
echo.
echo ERREUR : Tomcat n'a pas repondu sur http://localhost:8080.
echo   Verifiez que %CATALINA_HOME%\logs contient le fichier
echo   wattplan-rest.log, et que le port 8080 est libre.
echo.
pause
goto fin

:erreur_copie
echo.
echo ERREUR : impossible de copier le .war dans %CATALINA_HOME%\webapps.
echo   Droits insuffisants ou dossier protege : lancez le script en
echo   administrateur, ou copiez le fichier a la main.
echo.
pause
goto fin

:erreur_client
echo.
echo ERREUR : l'interface graphique ne s'est pas lancee.
echo   Verifiez que le proxy SOAP a bien ete genere (dossier
echo   wattplan-client\target\generated-sources) en relancant :
echo       mvn -pl wattplan-client generate-sources
echo.
pause
goto fin

:fin
endlocal
