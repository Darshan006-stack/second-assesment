
pipeline {
    agent any

    tools {
        jdk 'JDK25'
        maven 'maven3'
    }

    options {
        skipDefaultCheckout(true)
    }

    triggers {
        pollSCM('H/5 * * * *')
    }

    stages {

        stage('SCM Synchronization') {
            steps {
                echo 'Pulling latest code from GitHub...'
                checkout scm
            }
        }

        stage('Static Verification') {
            steps {
                echo 'Validating Maven project...'
                bat 'mvn validate'
            }
        }

        stage('Compilation & Automated Testing') {
            steps {
                echo 'Building and testing calculator...'
                bat 'mvn clean package'
            }

            post {
                always {
                    echo 'Publishing Unit Test Results...'
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    withCredentials([
                        string(
                            credentialsId: 'sonar-token',
                            variable: 'SONAR_TOKEN'
                        )
                    ]) {
                        bat '''
                            mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.8.0.7211:sonar ^
                            -Dsonar.projectKey=second-assessment ^
                            -Dsonar.projectName=second-assessment ^
                            -Dsonar.token=%SONAR_TOKEN%
                        '''
                    }
                }
            }
        }
    }
}
