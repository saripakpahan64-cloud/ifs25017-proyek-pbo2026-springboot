pipeline {
    agent any
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Siapkan JDK 25') {
            steps {
                script {
                    env.JAVA_HOME = sh(returnStdout: true, script: '''#!/bin/sh
                        set -e
                        is25() { [ -x "$1/bin/javac" ] && [ "$("$1/bin/javac" -version 2>&1 | cut -d' ' -f2 | cut -d. -f1 | cut -d- -f1)" = "25" ]; }

                        # 1) Pakai JDK 25 yang sudah ada di agent
                        if command -v javac >/dev/null 2>&1; then
                            SYS="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
                            if is25 "$SYS"; then echo "$SYS"; exit 0; fi
                        fi

                        # 2) Kalau tidak ada, unduh Temurin 25 sekali lalu simpan
                        DIR="$HOME/.jdks/temurin-25"
                        if ! is25 "$DIR"; then
                            case "$(uname -m)" in
                                x86_64) ARCH=x64 ;;
                                aarch64|arm64) ARCH=aarch64 ;;
                                *) echo "Arsitektur tidak didukung: $(uname -m)" >&2; exit 1 ;;
                            esac
                            URL="https://api.adoptium.net/v3/binary/latest/25/ga/linux/$ARCH/jdk/hotspot/normal/eclipse"
                            rm -rf "$DIR"
                            mkdir -p "$DIR"
                            if command -v curl >/dev/null 2>&1; then
                                curl -fsSL "$URL" -o "$DIR.tar.gz"
                            else
                                wget -q "$URL" -O "$DIR.tar.gz"
                            fi
                            tar -xzf "$DIR.tar.gz" -C "$DIR" --strip-components=1
                            rm -f "$DIR.tar.gz"
                        fi
                        is25 "$DIR"
                        echo "$DIR"
                    ''').trim()
                }
                sh '"$JAVA_HOME/bin/java" -version'
            }
        }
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
        // Dulu pipeline berhenti di sini: jar jadi tapi tidak pernah dijalankan -> nginx 502.
        stage('Deploy') {
            when { expression { sh(returnStatus: true, script: 'command -v docker >/dev/null 2>&1') == 0 } }
            steps {
                sh 'docker compose up -d --build --remove-orphans'
                sh '''#!/bin/sh
                    for i in $(seq 1 30); do
                        STATUS="$(docker compose ps --format '{{.Health}}' app 2>/dev/null | head -n1)"
                        echo "app health: ${STATUS:-unknown}"
                        [ "$STATUS" = "healthy" ] && exit 0
                        sleep 5
                    done
                    docker compose logs --tail=100 app
                    exit 1
                '''
            }
        }
    }
}
