pipeline {
    agent any

    tools {
        maven 'Maven'
    }

    environment {
        DOCKER_REGISTRY = "localhost:5000"
        IMAGE_NAME      = "backend-app"
        IMAGE_TAG       = "latest"
        DOCKER_CREDS    = "docker-registry-creds"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    withEnv(['JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64']) {
                        sh 'mvn clean package -DskipTests'
                    }
                }
            }
        }

        stage('Docker Build') {
            steps {
                dir('backend') {
                    // 1. On construit l'image avec le nom exact demandé : backend-app:latest
                    sh "docker build -t ${IMAGE_NAME}:${IMAGE_TAG} ."
                    
                    // 2. On la tague pour pouvoir la pousser vers le registre privé
                    sh "docker tag ${IMAGE_NAME}:${IMAGE_TAG} ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
                }
            }
        }

        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: "${DOCKER_CREDS}", 
                                                  passwordVariable: 'DOCKER_PASSWORD', 
                                                  usernameVariable: 'DOCKER_USERNAME')]) {
                    sh "docker login ${DOCKER_REGISTRY} -u ${DOCKER_USERNAME} -p ${DOCKER_PASSWORD}"
                    sh "docker push ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
                }
            }
        }

        stage('Déploiement MySQL') {
            steps {
                sh 'docker stop mysql || true'
                sh 'docker rm mysql || true'
                sh 'docker run -d --name mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db -p 3306:3306 mysql:8.0'
                sh 'sleep 30' 
            }
        }

        stage('Déploiement backend-app') {
            steps {
                sh 'docker stop backend-app || true'
                sh 'docker rm backend-app || true'
                sh "docker pull ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
                sh "docker run -d --name backend-app --link mysql:mysql -p 8081:8080 ${DOCKER_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"
            }
        }

        stage('Vérification avec logs') {
            steps {
                sh 'docker ps'
                sleep 15 
                sh 'docker logs backend-app'
            }
        }
    }
}
