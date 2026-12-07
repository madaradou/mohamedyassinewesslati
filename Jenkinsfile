pipeline {
    agent any
    tools {
        jdk 'JAVA_HOME'
        maven 'M2_HOME'
    }
    environment {
        IMAGE    = 'backend-app:latest'
        REGISTRY = 'localhost:5000'
        HUB_REPO = 'madaradou/backend-app:latest'
        NETWORK  = 'devops-net'
    }
    stages {
        stage('Git') {
            steps { checkout scm }
        }
        stage('Backend - Build & Test') {
            steps { dir('backend') { sh 'chmod +x mvnw && ./mvnw clean package' } }
        }
        stage('Backend - SonarQube') {
            steps {
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh './mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:sonar'
                    }
                }
            }
        }
        stage('Backend - Quality Gate') {
            steps { timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Frontend - Install') {
            steps { dir('frontend') { sh 'node -v && npm ci' } }
        }
        stage('Frontend - Build & Test') {
            steps {
                dir('frontend') {
                    sh 'npm run build'
                    sh 'npm run test:ci'
                }
            }
        }
        stage('Frontend - SonarQube') {
            steps {
                dir('frontend') {
                    script {
                        def scannerHome = tool name: 'SonarScanner', type: 'hudson.plugins.sonar.SonarRunnerInstallation'
                        withSonarQubeEnv('SonarQube') {
                            sh "${scannerHome}/bin/sonar-scanner"
                        }
                    }
                }
            }
        }
        stage('Frontend - Quality Gate') {
            steps { timeout(time: 5, unit: 'MINUTES') { waitForQualityGate abortPipeline: true } }
        }
        stage('Docker Build') {
            steps { sh 'docker build -t $IMAGE backend' }
        }
        stage('Docker Push') {
            steps {
                withCredentials([usernamePassword(credentialsId: 'registry-cred',
                        usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
                    sh 'echo $REG_PASS | docker login $REGISTRY -u $REG_USER --password-stdin'
                    sh 'docker tag $IMAGE $REGISTRY/$IMAGE'
                    sh 'docker push $REGISTRY/$IMAGE'
                }
                withCredentials([usernamePassword(credentialsId: 'dockerhub-cred',
                        usernameVariable: 'HUB_USER', passwordVariable: 'HUB_PASS')]) {
                    sh 'echo $HUB_PASS | docker login -u $HUB_USER --password-stdin'
                    sh 'docker tag $IMAGE $HUB_REPO'
                    sh 'docker push $HUB_REPO'
                }
            }
        }
        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect $NETWORK >/dev/null 2>&1 || docker network create $NETWORK
                    if [ -z "$(docker ps -q -f name=^mysql$)" ]; then
                        docker rm -f mysql 2>/dev/null || true
                        docker run -d --name mysql --network $NETWORK \
                            -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=test_db \
                            -v mysql-data:/var/lib/mysql -p 3306:3306 mysql:8.0
                    fi
                    for i in $(seq 1 30); do
                        docker exec mysql mysqladmin ping -h localhost -proot --silent && break
                        sleep 3
                    done
                '''
            }
        }
        stage('Deploy backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app 2>/dev/null || true
                    docker pull $REGISTRY/$IMAGE
                    docker run -d --name backend-app --network $NETWORK -p 8089:8080 \
                        -e JAVA_TOOL_OPTIONS="-Xmx256m" \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/test_db?createDatabaseIfNotExist=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $REGISTRY/$IMAGE
                '''
            }
        }
        stage('Verification') {
            steps {
                sh '''
                    for i in $(seq 1 40); do
                        docker logs backend-app 2>&1 | grep -q "Started BackendApplication" && break
                        sleep 3
                    done
                    docker ps
                    docker logs backend-app 2>&1 | tail -20
                    docker logs backend-app 2>&1 | grep "Started BackendApplication"
                '''
            }
        }
    }
    post {
        always {
            junit allowEmptyResults: true, testResults: 'backend/target/surefire-reports/*.xml'
            archiveArtifacts artifacts: 'backend/target/*.jar, frontend/dist/**', allowEmptyArchive: true
        }
    }
}