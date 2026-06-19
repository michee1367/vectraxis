# ==========================================
# 1. Étape de Build (Utilisation d'une image Maven officielle)
# ==========================================
FROM maven:3.9-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Étape cruciale : On copie d'abord les fichiers de configuration pour mettre les dépendances en cache
COPY pom.xml .
COPY shared/common-lib/pom.xml shared/common-lib/
COPY services/core/pom.xml services/core/

# On télécharge les dépendances
RUN mvn dependency:go-offline -B -pl services/core -am \
    -Dmaven.wagon.http.retryHandler.count=3 \
    -Dmaven.wagon.http.connectionTimeOut=600000 \
    -Dmaven.wagon.http.readTimeOut=600000

# Maintenant, on copie le reste du code source
COPY shared/ shared/
COPY services/core/ services/core/

# Compilation
RUN mvn package -pl services/core -am -DskipTests -B

# >>> C'EST ICI QU'IL FAUT FAIRE LE LS POUR VOIR LE DOSSIER TARGET DEL'ÉTAPE DE BUILD <<<
RUN ls -la /app/services/core/target/

# ==========================================
# 2. Étape de Runtime (Légère et sécurisée)
# ==========================================
FROM eclipse-temurin:21-jre-alpine

# Installation de wget pour le healthcheck + création de l'utilisateur sécurisé
RUN apk add --no-cache wget && \
    addgroup -S vectraxis && \
    adduser -S vectraxis -G vectraxis

WORKDIR /app

# Sécurisation des dossiers
RUN chown vectraxis:vectraxis /app

# CORRECTION DU COPY : On utilise *-SNAPSHOT.jar au lieu de core-*.jar 
# Cela évite de copier le fichier .jar.original qui fait planter Java
COPY --from=builder --chown=vectraxis:vectraxis /app/services/core/target/*-SNAPSHOT.jar app.jar

# On passe à l'utilisateur non-root avant d'exécuter
USER vectraxis

EXPOSE 8083

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s \
  CMD wget -qO- http://localhost:8083/actuator/health/liveness || exit 1

#RUN tail -f /dev/null
#ENTRYPOINT tail -f /dev/null

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]