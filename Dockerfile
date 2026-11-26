# Image légère contenant uniquement Java 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
# Copier le .jar généré par Maven
COPY target/*.jar app.jar
# Port de Spring Boot
EXPOSE 8080
# Lancer l'application
ENTRYPOINT ["java", "-jar", "app.jar"]
