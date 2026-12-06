
pipeline {
    agent any

    options {
        timestamps()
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
                '''
            }
        }

        stage('Build and Test') {
            steps {
                withCredentials([
                    file(credentialsId: 'spring-env-file', variable: 'ENV_FILE')
                ]) {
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
                archiveArtifacts(
                    artifacts: 'target/*.jar',
                    fingerprint: true
                )
            }
        }
    }

    post {
        success {
            echo 'Spring Boot build successful!'
        }

        failure {
            echo 'Spring Boot build failed!'
        }
    }
}
