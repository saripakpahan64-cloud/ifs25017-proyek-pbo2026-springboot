pipeline {
    agent any
    tools { jdk 'jdk-25' }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build & Test') {
            steps {
                sh 'chmod +x mvnw && ./mvnw -B clean verify'
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/site/jacoco/**'
                }
            }
        }
        stage('SonarQube') {
            steps {
                withSonarQubeEnv('sonarqube') {
                    sh './mvnw -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=ifs25017-proyek-pbo2026-springboot-kopicraft'
                }
            }
        }
        stage('Package') {
            steps { sh './mvnw -B -DskipTests -Pproduction package' }
        }
    }
}
