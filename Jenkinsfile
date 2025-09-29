pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'daniilsavko/spring-todo-app'
        DOCKER_CREDENTIALS = 'docker-hub-credentials'
    }

    tools {
        maven 'M3'
        jdk 'jdk17'
    }

    stages {
        stage('Build and Test PR') {
            when {
                changeRequest target: 'dev'
            }
            steps {
                script {
                    echo "Building and testing Pull Request to dev"
                    sh 'mvn clean install'
                }
            }
            post {
                always {
                    junit 'target/surefire-reports/**/*.xml'
                }
            }
        }

        stage('Build Docker Image') {
            when {
                branch 'master'
            }
            steps {
                script {
                    echo "Building Docker image for master branch"
                    sh 'mvn clean package -DskipTests'

                    docker.build("${DOCKER_IMAGE}:${env.BUILD_NUMBER}")
                }
            }
        }

        stage('Test Docker Image') {
            when {
                branch 'master'
            }
            steps {
                script {
                    echo "Testing Docker image"
                    sh '''
                        docker run -d --name test-container -p 8080:8080 ${DOCKER_IMAGE}:${env.BUILD_NUMBER}
                        sleep 30
                        # Базовая проверка здоровья приложения
                        curl -f http://localhost:8080/actuator/health || exit 1
                        docker stop test-container
                        docker rm test-container
                    '''
                }
            }
        }

        stage('Push to Docker Hub') {
            when {
                branch 'master'
            }
            steps {
                script {
                    echo "Pushing Docker image to Docker Hub"

                    withCredentials([usernamePassword(
                        credentialsId: env.DOCKER_CREDENTIALS,
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )]) {
                        sh "echo ${DOCKER_PASSWORD} | docker login -u ${DOCKER_USERNAME} --password-stdin"
                    }

                    docker.withRegistry('', env.DOCKER_CREDENTIALS) {
                        docker.image("${DOCKER_IMAGE}:${env.BUILD_NUMBER}").push()
                        docker.image("${DOCKER_IMAGE}:latest").push()
                    }
                }
            }
        }
    }

    post {
        always {
            echo 'Pipeline completed'
            cleanWs()
        }
        success {
            echo 'Pipeline succeeded!'
        }
        failure {
            echo 'Pipeline failed!'
        }
    }
}