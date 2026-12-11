// Helper so the same pipeline works on Windows and Linux Jenkins agents
def run(String cmd) {
    if (isUnix()) { sh cmd } else { bat cmd }
}

pipeline {
    agent any

    tools {
        maven 'Maven3'   // Manage Jenkins > Tools > Maven installations (name must match)
        jdk   'JDK17'    // Manage Jenkins > Tools > JDK installations (name must match)
    }

    triggers {
        pollSCM('H/2 * * * *')   // checks GitHub every ~2 minutes (works without a public webhook)
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                run 'mvn -B clean compile'
            }
        }

        stage('Test') {
            steps {
                run 'mvn -B test'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                // 'SonarQube' = server name in Manage Jenkins > System > SonarQube servers
                withSonarQubeEnv('SonarQube') {
                    run 'mvn -B verify sonar:sonar'
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: false
                }
            }
        }
    }

    post {
        success { echo 'Pipeline finished: build, tests and SonarQube analysis OK.' }
        failure { echo 'Pipeline failed - check the stage logs.' }
    }
}
