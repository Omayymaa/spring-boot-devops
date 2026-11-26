pipeline {
    agent any

    stages {
        // 1. Récupérer le code depuis GitHub
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        // 2. Compiler, exécuter les tests et générer le .jar
        stage('Build & Test Maven') {
            steps {
                sh 'mvn clean package'
            }
        }

        // 3. Construire l'image Docker à partir du Dockerfile
        stage('Docker Build') {
            steps {
                sh 'docker build -t backend-app:latest .'
            }
        }

        // 4. Publier l'image dans le registre privé (Docker Hub)
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                 usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        # Connexion au registre avec les Credentials Jenkins
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        # Tag vers le dépôt privé puis publication
                        docker tag backend-app:latest $DOCKER_USER/backend-app:latest
                        docker push $DOCKER_USER/backend-app:latest
                    '''
                }
            }
        }

        // 5. Lancer le conteneur MySQL (créé une seule fois, puis réutilisé)
        stage('Déploiement MySQL') {
            steps {
                sh '''
                    # Réseau dédié pour que backend-app joigne MySQL par son nom
                    docker network create devops-net || true

                    if [ -n "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker start mysql
                    else
                        docker run -d --name mysql --network devops-net \
                          -e MYSQL_ROOT_PASSWORD=root \
                          -e MYSQL_DATABASE=test_db \
                          -v mysql-data:/var/lib/mysql \
                          mysql:8.0
                    fi

                    # Attendre que MySQL soit prêt (max ~90 s)
                    for i in $(seq 1 30); do
                        docker exec mysql mysqladmin ping -uroot -proot --silent && break
                        sleep 3
                    done
                '''
            }
        }

        // 6. Remplacer l'ancien backend par la nouvelle image publiée
        stage('Déploiement backend-app') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub-creds',
                                 usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_PASS')]) {
                    sh '''
                        # Arrêter et supprimer l'ancien conteneur s'il existe
                        docker rm -f backend-app || true

                        # Récupérer l'image depuis le registre privé
                        echo "$DOCKER_PASS" | docker login -u "$DOCKER_USER" --password-stdin
                        docker pull $DOCKER_USER/backend-app:latest

                        # Lancer le nouveau conteneur connecté à MySQL
                        docker run -d --name backend-app --network devops-net \
                          -p 8090:8080 --restart on-failure \
                          -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                          -e SPRING_DATASOURCE_USERNAME=root \
                          -e SPRING_DATASOURCE_PASSWORD=root \
                          $DOCKER_USER/backend-app:latest
                    '''
                }
            }
        }

        // 7. Vérifier les conteneurs et le démarrage du backend
        stage('Vérification') {
            steps {
                sh '''
                    docker ps

                    # Attendre le message de démarrage de Spring Boot (max ~100 s)
                    for i in $(seq 1 20); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 5
                    done

                    docker logs backend-app
                    # Échoue si le backend n'a pas démarré
                    docker logs backend-app 2>&1 | grep "Started BackendApplication"
                '''
            }
        }
    }

    post {
        // Toujours se déconnecter du registre
        always {
            sh 'docker logout || true'
        }
    }
}
