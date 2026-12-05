FROM maven:3.9.12-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# 1️⃣ Utilise l’image OpenJDK 21
FROM eclipse-temurin:21.0.9_10-jre-alpine-3.23

# 2️⃣ Définit le répertoire de travail
WORKDIR /app

# 3️⃣ Copie le JAR généré
COPY --from=build /app/target/*.jar app.jar

# 4️⃣ Expose le port utilisé par Spring Boot
EXPOSE 5000

# 5️⃣ Commande pour démarrer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]
