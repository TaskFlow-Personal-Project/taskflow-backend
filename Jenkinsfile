pipeline {
    agent any

    tools {
        jdk 'JDK17'
    }

    environment {
        APP_NAME = 'taskflow-backend'
        DOCKER_IMAGE_NAME = 'taskflow-backend'
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checkout source code'
                checkout scm
            }
        }

        stage('Grant Gradle Permission') {
            steps {
                echo 'Grant execute permission to gradlew'
                sh 'chmod +x ./gradlew'
            }
        }

        stage('Compile') {
            steps {
                echo 'Compile project and generate QueryDSL QClasses'
                sh './gradlew clean compileJava'
            }
        }

        stage('Build') {
            steps {
                echo 'Build Spring Boot application'
                sh './gradlew clean build -x test'
            }
        }

        stage('BootJar') {
            steps {
                echo 'Create executable Spring Boot jar'
                sh './gradlew bootJar'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Build Docker image'
                sh 'docker build -t ${DOCKER_IMAGE_NAME}:latest .'
            }
        }
    }

    post {
        success {
            echo 'Jenkins pipeline completed successfully.'
        }

        failure {
            echo 'Jenkins pipeline failed.'
        }

        always {
            echo 'Clean Jenkins workspace'
            cleanWs()
        }
    }
}