
pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'Maven'
    }

    stages {

        stage('GitHub Checkout') {
            steps {
                checkout scm
                echo 'Code downloaded from GitHub successfully'
            }
        }

        stage('Compile') {
            steps {
                bat 'java -version'
                bat 'mvn -B clean compile'
            }
        }

        stage('JUnit Testing') {
            steps {
                bat 'mvn -B test'
            }
        }

        stage('Build Verification') {
            steps {
                bat 'mvn -B verify'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withCredentials([
                    string(
                        credentialsId: 'sonar-token',
                        variable: 'SONAR_TOKEN'
                    )
                ]) {
                    bat 'mvn -B sonar:sonar -Dsonar.projectKey=second-assesment -Dsonar.host.url=http://localhost:9000 -Dsonar.token=%SONAR_TOKEN%'
                }
            }
        }
    }

    post {
        always {
            junit testResults: 'target/surefire-reports/*.xml',
                  allowEmptyResults: true
        }

        success {
            echo 'CI PIPELINE EXECUTED SUCCESSFULLY!'
        }

        failure {
            echo 'CI PIPELINE FAILED. CHECK CONSOLE OUTPUT.'
        }
    }
}
