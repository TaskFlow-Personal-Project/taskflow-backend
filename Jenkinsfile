pipeline {
    agent any

    tools {
        jdk 'JDK17'
    }

    environment {
        APP_NAME = 'taskflow-backend'
        DOCKER_IMAGE_NAME = 'taskflow-backend'

        AWS_REGION = 'ap-northeast-2'
        AWS_ACCOUNT_ID = '533267241467'
        ECR_REPOSITORY = 'taskflow-backend'
        ECR_URI = "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}"
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Checkout source code'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo 'Build Spring Boot jar'
                sh 'chmod +x ./gradlew'
                sh './gradlew --no-daemon clean bootJar -x test'
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Build Docker image'
                sh 'docker build -t ${DOCKER_IMAGE_NAME}:latest .'
            }
        }

        stage('ECR Login') {
            steps {
                echo 'Login to Amazon ECR'
                sh '''
                    aws ecr get-login-password --region ${AWS_REGION} | \
                    docker login \
                    --username AWS \
                    --password-stdin \
                    ${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com
                '''
            }
        }

        stage('Docker Push') {
            steps {
                echo 'Push Docker image to Amazon ECR'
                sh '''
                    docker tag ${DOCKER_IMAGE_NAME}:latest ${ECR_URI}:latest
                    docker push ${ECR_URI}:latest
                '''
            }
        }

        stage('Deploy') {
            steps {
                echo 'Deploy latest image'
                sh '''
                    ssh \
                    -o StrictHostKeyChecking=no \
                    ubuntu@172.31.35.17 \
                    "/home/ubuntu/taskflow/deploy.sh"
                '''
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