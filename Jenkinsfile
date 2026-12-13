pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'akashd13/search-api'
        CONTAINER_NAME = 'search-api'
        APP_PORT = '8081'
        CONTAINER_PORT = '8080'
        NETWORK = 'app-network'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out source code'
                checkout scm
            }
        }

        stage('Environment Check') {
            steps {
                sh '''
                    java -version
                    git --version
                    docker version
                '''
            }
        }

        stage('Build and Test') {
            steps {
                withCredentials([file(credentialsId: 'spring-env-file', variable: 'ENV_FILE')]) {
                    sh '''
                        set -a
                        . "$ENV_FILE"
                        set +a

                        chmod +x mvnw
                        ./mvnw -B clean verify
                    '''
                }
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts(artifacts: 'target/*.jar', fingerprint: true)
            }
        }

        stage('Build Docker Image') {
            steps {
                sh 'docker build -t $DOCKER_IMAGE:$BUILD_NUMBER -t $DOCKER_IMAGE:latest .'
            }
        }

        stage('Push to Docker Hub') {
            steps {
                withCredentials([usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASSWORD')]) {
                    sh '''
                        echo "$DOCKER_PASSWORD" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push $DOCKER_IMAGE:$BUILD_NUMBER
                        docker push $DOCKER_IMAGE:latest
                        docker logout
                    '''
                }
            }
        }

        stage('Deploy') {
            steps {
                withCredentials([file(credentialsId: 'spring-env-file', variable: 'ENV_FILE')]) {
                    sh '''
                        docker rm -f $CONTAINER_NAME || true

                        docker run -d \
                            --name $CONTAINER_NAME \
                            --restart unless-stopped \
                            --network $NETWORK \
                            --env-file "$ENV_FILE" \
                            -p $APP_PORT:$CONTAINER_PORT \
                            $DOCKER_IMAGE:$BUILD_NUMBER
                    '''
                }
            }
        }

        stage('Verify') {
            steps {
                // Jenkins must be on app-network to reach the container by name
                sh '''
                    for i in $(seq 1 30); do
                        curl -s -o /dev/null http://$CONTAINER_NAME:$CONTAINER_PORT/ && exit 0
                        sleep 3
                    done
                    docker logs --tail 100 $CONTAINER_NAME
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'Build and deployment successful!'
        }
        failure {
            echo 'Pipeline failed!'
        }
        always {
            echo 'Pipeline execution finished.'
        }
    }
}