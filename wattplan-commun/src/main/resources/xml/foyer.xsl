<?xml version="1.0" encoding="UTF-8"?>
<!--
  ============================================================================
  WattPlan - Feuille de style XSLT
  ============================================================================
  Transforme le document foyer-exemple.xml en une PAGE HTML lisible
  (tableau des appareils par foyer). Utilisée par la classe DemoXML :
       OutilsXML.transformer(document, foyer.xsl)
  Remarque : la page HTML produite ici sert uniquement de démonstration XML/XSLT ;
  ce n'est pas l'interface graphique de l'application (qui est en Swing).
-->
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">

    <xsl:output method="html" encoding="UTF-8" indent="yes"/>

    <!-- Modèle appliqué à la racine du document -->
    <xsl:template match="/wattplan">
        <html>
            <head>
                <title>WattPlan - Foyers et appareils</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 24px; color: #222; }
                    h1 { color: #1f6f43; }
                    table { border-collapse: collapse; margin-bottom: 24px; }
                    th, td { border: 1px solid #999; padding: 4px 10px; text-align: left; }
                    th { background: #e8f3ec; }
                    .source { font-weight: bold; }
                </style>
            </head>
            <body>
                <h1>WattPlan - Foyers et appareils</h1>
                <p style="color:#555;margin-top:-8px;">
                    Page HTML générée par transformation XSLT (foyer.xsl) depuis foyer-exemple.xml
                </p>

                <!-- Boucle sur chaque foyer -->
                <xsl:for-each select="foyer">
                    <h2>
                        <xsl:value-of select="nom"/>
                        (ville : <xsl:value-of select="@ville"/>)
                    </h2>

                    <p class="source">
                        Source de secours :
                        <xsl:value-of select="sourceSecours/@type"/>
                    </p>

                    <table>
                        <tr>
                            <th>Appareil</th>
                            <th>Puissance (W)</th>
                            <th>Quantité</th>
                            <th>Heures / jour</th>
                            <th>Priorité</th>
                        </tr>
                        <!-- Tri par priorité puis par nom -->
                        <xsl:for-each select="appareil">
                            <xsl:sort select="@priorite" data-type="number"/>
                            <xsl:sort select="nom"/>
                            <tr>
                                <td><xsl:value-of select="nom"/></td>
                                <td><xsl:value-of select="puissanceW"/></td>
                                <td><xsl:value-of select="quantite"/></td>
                                <td><xsl:value-of select="heuresParJour"/></td>
                                <td><xsl:value-of select="@priorite"/></td>
                            </tr>
                        </xsl:for-each>
                    </table>

                    <!-- Condition : afficher la réserve selon le type de source -->
                    <xsl:choose>
                        <xsl:when test="sourceSecours/@type = 'BATTERIE'">
                            <p>Réserve batterie :
                                <xsl:value-of select="sourceSecours/reserveActuelleKwh"/> kWh
                                /
                                <xsl:value-of select="sourceSecours/reserveMaxKwh"/> kWh
                            </p>
                        </xsl:when>
                        <xsl:when test="sourceSecours/@type = 'GROUPE'">
                            <p>Réservoir du groupe :
                                <xsl:value-of select="sourceSecours/reserveActuellePourcent"/> %
                            </p>
                        </xsl:when>
                        <xsl:otherwise>
                            <p>Aucune source de secours.</p>
                        </xsl:otherwise>
                    </xsl:choose>
                </xsl:for-each>

                <h2>Journal des coupures</h2>
                <table>
                    <tr>
                        <th>Date</th>
                        <th>Heure</th>
                        <th>Quartier</th>
                        <th>Durée (min)</th>
                    </tr>
                    <xsl:for-each select="journalCoupures/coupure">
                        <tr>
                            <td><xsl:value-of select="dateCoupure"/></td>
                            <td><xsl:value-of select="heureDebut"/></td>
                            <td><xsl:value-of select="quartier"/></td>
                            <td><xsl:value-of select="dureeMinutes"/></td>
                        </tr>
                    </xsl:for-each>
                </table>
                <p style="color:#777;font-size:12px;margin-top:24px;">
                    Document validé par wattplan.xsd - démonstration XML/XSLT du TP1.
                </p>
            </body>
        </html>
    </xsl:template>

</xsl:stylesheet>
