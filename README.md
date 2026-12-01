# spring-boot-devops

Pipeline CD Jenkins pour une application Spring Boot conteneurisée.

Git → Jenkins → Build & Test Maven → Docker Build → Docker Push → Déploiement MySQL → Déploiement backend-app → Vérification

- Image : `backend-app:latest` (registre privé Docker Hub)
- Conteneurs : `mysql`, `backend-app` (port 8090)
Test webhook SonarQube - Tue Dec  1 16:22:57 CET 2026
