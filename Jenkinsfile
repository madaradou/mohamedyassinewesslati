pipeline {
    agent any
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }
    environment {
        IMAGE    = 'backend-app:latest'
        REGISTRY = 'localhost:5000'
        NETWORK  = 'devops-net'
    }
    stages {
        stage('Git') {
            steps {
                checkout scm
            }
        }
        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'chmod +x mvnw && ./mvnw clean package'
                }
            }
        }
        stage('Docker Build') {
            steps {
                sh 'docker build -t $IMAGE backend'
            }
        }
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry-cred',
                        usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
                    sh 'echo $REG_PASS | docker login $REGISTRY -u $REG_USER --password-stdin'
                    sh 'docker tag $IMAGE $REGISTRY/$IMAGE'
                    sh 'docker push $REGISTRY/$IMAGE'
                }
            }
        }
        stage('Déploiement MySQL') {
            steps {
                sh '''
                    docker network inspect $NETWORK >/dev/null 2>&1 || docker network create $NETWORK
                    if [ -z "$(docker ps -q -f name=^mysql$)" ]; then
                        docker rm -f mysql 2>/dev/null || true
                        docker run -d --name mysql --network $NETWORK \
                            -e MYSQL_ROOT_PASSWORD=root \
                            -e MYSQL_DATABASE=test_db \
                            -v mysql-data:/var/lib/mysql \
                            -p 3306:3306 \
                            mysql:8.0
                    fi
                    for i in $(seq 1 30); do
                        docker exec mysql mysqladmin ping -h localhost -proot --silent && break
                        sleep 3
                    done
                '''
            }
        }
        stage('Déploiement backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app 2>/dev/null || true
                    docker pull $REGISTRY/$IMAGE
                    docker run -d --name backend-app --network $NETWORK \
                        -p 8089:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $REGISTRY/$IMAGE
                '''
            }
        }
        stage('Vérification') {
            steps {
                sh '''
                    for i in $(seq 1 30); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 3
                    done
                    docker ps
                    docker logs backend-app
                    docker logs backend-app 2>&1 | grep "Started BackendApplication"
                '''
            }
        }
    }
}
